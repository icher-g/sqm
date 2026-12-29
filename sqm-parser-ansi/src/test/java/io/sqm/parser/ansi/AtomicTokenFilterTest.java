package io.sqm.parser.ansi;

import io.sqm.core.ClassifierExpr;
import io.sqm.core.Expression;
import io.sqm.core.FunctionExpr;
import io.sqm.core.LiteralExpr;
import io.sqm.core.MatchNumberExpr;
import io.sqm.core.Node;
import io.sqm.core.PatternColumnExpr;
import io.sqm.core.PatternMeasure;
import io.sqm.core.PatternNavigationExpr;
import io.sqm.parser.DefaultParseContext;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.MatchResult;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.ParsersRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.func;
import static io.sqm.dsl.Dsl.lit;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtomicTokenFilterTest {

    @Test
    void filtersInPatternScopeAndKeepsPatternCandidatesBeforeFunctions() {
        var repository = Parsers.ansiCopy();
        assertEquals(List.of(FunctionExpr.class), repository.atomicTypes(TokenType.IDENT, false));
        assertEquals(List.of(
            ClassifierExpr.class, MatchNumberExpr.class, PatternNavigationExpr.class, PatternColumnExpr.class,
            FunctionExpr.class
        ), repository.atomicTypes(TokenType.IDENT, true));

        var parser = new NumericFunctionParser();
        repository.register(parser).registerAtomicHints(FunctionExpr.class, TokenType.NUMBER);
        var context = ParseContext.of(specs(repository));
        var result = context.parse(PatternMeasure.class, "'sample' AS label");

        assertTrue(result.ok(), result::errorMessage);
        assertEquals(lit("sample"), result.value().expression());
        assertEquals(0, parser.probes);
    }

    @Test
    void usesTheActiveHintBeforeProbingTheParser() {
        var repository = Parsers.ansiCopy();
        var parser = new NumericFunctionParser();
        repository.register(parser).registerAtomicHints(FunctionExpr.class, TokenType.NUMBER);
        var context = ParseContext.of(specs(repository));

        assertEquals(col("value"), context.parse(Expression.class, "value").value());
        assertEquals(0, parser.probes);
        assertEquals(func("numeric"), context.parse(Expression.class, "7").value());
        assertEquals(1, parser.probes);

        repository.registerAtomicHints(FunctionExpr.class);

        assertEquals(col("value"), context.parse(Expression.class, "value").value());
        assertEquals(2, parser.probes);
    }

    @Test
    void replacingAPrewarmedParserDiscardsItsTokenHintInBothScopes() {
        var repository = Parsers.ansiCopy();
        var context = ParseContext.of(specs(repository));
        assertInstanceOf(LiteralExpr.class, context.parse(Expression.class, "7").value());
        assertFalse(repository.atomicTypes(TokenType.NUMBER, false).contains(FunctionExpr.class));
        assertFalse(repository.atomicTypes(TokenType.NUMBER, true).contains(FunctionExpr.class));

        repository.register(new NumericFunctionParser());

        assertEquals(func("numeric"), context.parse(Expression.class, "7").value());
        assertEquals(func("numeric"), context.parse(PatternMeasure.class, "7 AS label").value().expression());
    }

    @Test
    void customCandidateSelectionCanExposeTokensOutsideRepositoryHints() {
        var specs = new AnsiSpecs();
        assertFalse(specs.parsers().atomicTypes(TokenType.NUMBER, false).contains(FunctionExpr.class));
        var context = new DefaultParseContext(specs) {
            @Override
            public List<Class<? extends Expression>> atomicTypes(TokenType token) {
                return token == TokenType.NUMBER ? List.of(FunctionExpr.class) : super.atomicTypes(token);
            }

            @Override
            public <T extends Node> MatchResult<? extends T> parseIfMatch(Class<T> type, Cursor cur) {
                if (type == FunctionExpr.class && cur.consumeIf(TokenType.NUMBER)) {
                    return MatchResult.matched(ParseResult.ok(type.cast(func("numeric"))));
                }
                return super.parseIfMatch(type, cur);
            }
        };

        assertEquals(func("numeric"), context.parse(Expression.class, "7").value());
        assertEquals(func("numeric"), context.parse(PatternMeasure.class, "7 AS label").value().expression());
    }

    @Test
    void customContextSelectsAtomicCandidatesInsidePatternScope() {
        var context = new DefaultParseContext(new AnsiSpecs()) {
            @Override
            public List<Class<? extends Expression>> atomicTypes(TokenType token) {
                return List.of(FunctionExpr.class);
            }
        };

        var result = context.parse(PatternMeasure.class, "CLASSIFIER() AS label");

        assertTrue(result.ok(), result::errorMessage);
        assertInstanceOf(FunctionExpr.class, result.value().expression());
    }

    @Test
    void malformedCastReturnsTheMatchedParsersError() {
        var result = ParseContext.of(new AnsiSpecs()).parse(Expression.class, "CAST(value)");

        assertTrue(result.isError());
        assertTrue(result.errorMessage().contains("AS"), result::errorMessage);
    }

    private static AnsiSpecs specs(ParsersRepository repository) {
        return new AnsiSpecs() {
            @Override
            public ParsersRepository parsers() {
                return repository;
            }
        };
    }

    private static final class NumericFunctionParser extends FunctionExprParser {
        private int probes;

        @Override
        public boolean match(Cursor cursor, ParseContext context) {
            probes++;
            return cursor.match(TokenType.NUMBER);
        }

        @Override
        public ParseResult<FunctionExpr> parse(Cursor cursor, ParseContext context) {
            cursor.expect("Expected number", TokenType.NUMBER);
            return ParseResult.ok(func("numeric"));
        }
    }
}
