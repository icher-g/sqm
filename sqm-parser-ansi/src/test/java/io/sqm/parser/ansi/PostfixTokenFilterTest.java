package io.sqm.parser.ansi;

import io.sqm.core.AddArithmeticExpr;
import io.sqm.core.ArraySliceExpr;
import io.sqm.core.ArraySubscriptExpr;
import io.sqm.core.AtTimeZoneExpr;
import io.sqm.core.CastExpr;
import io.sqm.core.CollateExpr;
import io.sqm.core.Expression;
import io.sqm.core.Node;
import io.sqm.core.SubArithmeticExpr;
import io.sqm.parser.DefaultParseContext;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.InfixParser;
import io.sqm.parser.spi.ListParser;
import io.sqm.parser.spi.MatchResult;
import io.sqm.parser.spi.MatchableParser;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;
import io.sqm.parser.spi.ParsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.BiFunction;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.type;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostfixTokenFilterTest {

    @Test
    void preservesBuiltInPostfixPrecedence() {
        var repository = Parsers.ansiCopy();
        var order = List.<Class<? extends Expression>>of(
            CastExpr.class, ArraySubscriptExpr.class, ArraySliceExpr.class, CollateExpr.class, AtTimeZoneExpr.class
        );
        order.forEach(repository::registerPostfixHints);

        assertEquals(order, repository.postfixTypes(TokenType.EOF));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void dispatchesPostfixTypesRegisteredAfterLookupWithOrWithoutAHint(boolean hinted) {
        var suffix = addColumnSuffix();
        var repository = Parsers.ansiCopy().register(suffix);
        assertTrue(repository.postfixTypes(TokenType.STRING).isEmpty());

        if (hinted) {
            repository.registerPostfixHints(AddArithmeticExpr.class, TokenType.STRING);
        } else {
            repository.registerPostfixHints(AddArithmeticExpr.class);
        }
        var context = ParseContext.of(specs(repository));

        assertEquals(col("name"), context.parse(Expression.class, "name").value());
        assertEquals(hinted ? 0 : 1, suffix.eofProbes);
        assertEquals(hinted ? List.of() : List.of(AddArithmeticExpr.class), repository.postfixTypes(TokenType.EOF));

        var result = context.parse(Expression.class, "name 'first' 'second'");
        assertTrue(result.ok(), result::errorMessage);
        assertEquals(col("name").add(col("first")).add(col("second")), result.value());
    }

    @Test
    void postfixReplacementKeepsPrecedenceAfterLookup() {
        var add = addColumnSuffix();
        var subtract = new StringSuffixParser<>(SubArithmeticExpr.class, (lhs, rhs) -> lhs.sub(col(rhs)));
        var repository = Parsers.ansiCopy()
            .register(add)
            .register(subtract)
            .registerPostfixHints(AddArithmeticExpr.class, TokenType.STRING)
            .registerPostfixHints(SubArithmeticExpr.class, TokenType.STRING);
        var context = ParseContext.of(specs(repository));
        assertEquals(col("name").add(col("other")), context.parse(Expression.class, "name 'other'").value());

        repository.register(
            new StringSuffixParser<>(AddArithmeticExpr.class, (lhs, rhs) -> lhs.add(col(rhs + "_new")))
        ).registerPostfixHints(AddArithmeticExpr.class);

        assertEquals(List.of(AddArithmeticExpr.class), repository.postfixTypes(TokenType.EOF));
        var result = context.parse(Expression.class, "name 'other'");
        assertTrue(result.ok(), result::errorMessage);
        assertEquals(col("name").add(col("other_new")), result.value());
    }

    @Test
    void updatingPostfixHintsKeepsTheHandlerAndItsAtomicHints() {
        var repository = Parsers.ansiCopy();
        var cast = repository.get(CastExpr.class);
        assertTrue(repository.postfixTypes(TokenType.STRING).isEmpty());
        assertFalse(repository.atomicTypes(TokenType.STRING, false).contains(CastExpr.class));

        repository.registerPostfixHints(CastExpr.class, TokenType.STRING);

        assertSame(cast, repository.get(CastExpr.class));
        assertEquals(List.of(CastExpr.class), repository.postfixTypes(TokenType.STRING));
        assertFalse(repository.atomicTypes(TokenType.STRING, false).contains(CastExpr.class));
    }

    @Test
    void skipsProbesAtEofAndDelegatesEligibleTokens() {
        var suffix = castSuffix();
        var repository = Parsers.ansiCopy().register(suffix).registerPostfixHints(CastExpr.class, TokenType.STRING);
        var context = ParseContext.of(specs(repository));

        assertEquals(col("name"), context.parse(Expression.class, "name").value());
        assertEquals(0, suffix.eofProbes);

        var cast = context.parse(Expression.class, "name 'text'");
        assertTrue(cast.ok(), cast::errorMessage);
        assertEquals(col("name").cast(type("text")), cast.value());
        assertEquals(0, suffix.eofProbes);
    }

    @Test
    void unhintedReplacementCanMatchPreviouslyFilteredTokens() {
        var suffix = castSuffix();
        var repository = Parsers.ansiCopy();
        var context = ParseContext.of(specs(repository));
        assertTrue(context.parse(Expression.class, "name 'text'").isError());

        repository.register(suffix);

        assertEquals(List.of(CastExpr.class), repository.postfixTypes(TokenType.STRING));
        assertEquals(List.of(CastExpr.class, ArraySubscriptExpr.class, ArraySliceExpr.class),
            repository.postfixTypes(TokenType.LBRACKET));
        assertEquals(col("name"), context.parse(Expression.class, "name").value());
        assertEquals(1, suffix.eofProbes);

        var cast = context.parse(Expression.class, "name 'text'");
        assertTrue(cast.ok(), cast::errorMessage);
        assertEquals(col("name").cast(type("text")), cast.value());
    }

    @Test
    void customCandidateSelectionCanExposeTokensOutsideRepositoryHints() {
        var specs = new AnsiSpecs();
        assertTrue(specs.parsers().postfixTypes(TokenType.STRING).isEmpty());
        var context = new DefaultParseContext(specs) {
            @Override
            public List<Class<? extends Expression>> postfixTypes(TokenType token) {
                return token == TokenType.STRING ? List.of(CastExpr.class) : super.postfixTypes(token);
            }

            @Override
            @SuppressWarnings("unchecked")
            public <O extends Node, T extends Node> MatchResult<? extends T> parseIfMatch(
                Class<T> type, O lhs, Cursor cur
            ) {
                if (type == CastExpr.class && cur.match(TokenType.STRING)) {
                    cur.advance();
                    var cast = ((Expression) lhs).cast(type("text"));
                    return MatchResult.matched(ParseResult.ok((T) cast));
                }
                return super.parseIfMatch(type, lhs, cur);
            }
        };

        var cast = context.parse(Expression.class, "name 'text'");
        assertTrue(cast.ok(), cast::errorMessage);
        assertEquals(col("name").cast(type("text")), cast.value());
    }

    @Test
    void customRepositoryCanReturnUnfilteredPostfixCandidates() {
        var suffix = castSuffix();
        var delegate = Parsers.ansiCopy().register(suffix).registerPostfixHints(CastExpr.class, TokenType.STRING);
        var repository = new DelegatingRepository(delegate) {
            @Override
            public List<Class<? extends Expression>> postfixTypes(TokenType token) {
                return List.of(CastExpr.class);
            }
        };
        var context = ParseContext.of(specs(repository));

        assertEquals(col("name"), context.parse(Expression.class, "name").value());
        assertEquals(1, suffix.eofProbes);
    }

    @Test
    void customRepositoryCanFilterPostfixCandidates() {
        var suffix = castSuffix();
        var delegate = Parsers.ansiCopy().register(suffix).registerPostfixHints(CastExpr.class, TokenType.STRING);
        var repository = new DelegatingRepository(delegate) {
            @Override
            public List<Class<? extends Expression>> postfixTypes(TokenType token) {
                return delegate.postfixTypes(token);
            }
        };
        var context = ParseContext.of(specs(repository));

        assertEquals(col("name"), context.parse(Expression.class, "name").value());
        assertEquals(0, suffix.eofProbes);
        assertEquals(col("name").cast(type("text")), context.parse(Expression.class, "name 'text'").value());
    }

    private static StringSuffixParser<CastExpr> castSuffix() {
        return new StringSuffixParser<>(CastExpr.class, (lhs, rhs) -> lhs.cast(type(rhs)));
    }

    private static StringSuffixParser<AddArithmeticExpr> addColumnSuffix() {
        return new StringSuffixParser<>(AddArithmeticExpr.class, (lhs, rhs) -> lhs.add(col(rhs)));
    }

    private static AnsiSpecs specs(ParsersRepository repository) {
        return new AnsiSpecs() {
            @Override
            public ParsersRepository parsers() {
                return repository;
            }
        };
    }

    private static class DelegatingRepository implements ParsersRepository {
        private final ParsersRepository delegate;

        private DelegatingRepository(ParsersRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public <T extends Node> Parser<T> get(Class<T> type) {
            return delegate.get(type);
        }

        @Override
        public <T extends Node> ParsersRepository register(Class<T> type, Parser<?> parser) {
            delegate.register(type, parser);
            return this;
        }

        @Override
        public <T extends Node> ListParser<T> getListParser(Class<T> elementType) {
            return delegate.getListParser(elementType);
        }
    }

    private static final class StringSuffixParser<T extends Expression>
        implements MatchableParser<T>, InfixParser<Expression, T> {

        private final Class<T> targetType;
        private final BiFunction<Expression, String, T> applySuffix;
        private int eofProbes;

        private StringSuffixParser(Class<T> targetType, BiFunction<Expression, String, T> applySuffix) {
            this.targetType = targetType;
            this.applySuffix = applySuffix;
        }

        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            if (cur.isEof()) {
                eofProbes++;
            }
            return cur.match(TokenType.STRING);
        }

        @Override
        public ParseResult<T> parse(Cursor cur, ParseContext ctx) {
            throw new AssertionError("This parser requires a left operand");
        }

        @Override
        public ParseResult<T> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            var token = cur.expect("Expected a suffix argument", TokenType.STRING);
            return ParseResult.ok(applySuffix.apply(lhs, token.lexeme()));
        }

        @Override
        public Class<T> targetType() {
            return targetType;
        }
    }
}
