package io.sqm.parser;

import io.sqm.core.*;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.InfixParser;
import io.sqm.parser.spi.MatchableParser;
import io.sqm.parser.spi.MatchResult;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static io.sqm.dsl.Dsl.*;

class AtomicExprParserTest {

    @Test
    void dialectAtomicHookTakesPrecedenceOverSharedParsing() {
        var expected = lit(42);
        var parser = new AtomicExprParser() {
            @Override
            protected MatchResult<? extends Expression> parseDialectExpression(Cursor cur, ParseContext ctx) {
                cur.expect("Expected dialect marker", TokenType.IDENT);
                return MatchResult.matched(ParseResult.ok(expected));
            }
        };
        var ctx = contextWithAtomicExprParsers();
        var cursor = Cursor.of("col", ctx.identifierQuoting());

        var parsed = parser.parse(cursor, ctx);

        assertTrue(parsed.ok(), parsed::errorMessage);
        assertSame(expected, parsed.value());
        assertTrue(cursor.match(TokenType.EOF));
    }

    @Test
    void dialectAtomicHookFailureDoesNotFallBackToSharedParsing() {
        var parser = new AtomicExprParser() {
            @Override
            protected MatchResult<? extends Expression> parseDialectExpression(Cursor cur, ParseContext ctx) {
                return MatchResult.matched(ParseResult.error("Invalid dialect expression", cur.fullPos()));
            }
        };
        var ctx = contextWithAtomicExprParsers();

        var parsed = parser.parse(Cursor.of("col", ctx.identifierQuoting()), ctx);

        assertTrue(parsed.isError());
        assertTrue(parsed.errorMessage().contains("Invalid dialect expression"));
    }

    @Test
    void dialectPostfixHooksCanChainBeforeSharedSuffixes() {
        var parser = new PostfixExprParser(new AtomicExprParser()) {
            @Override
            protected MatchResult<? extends Expression> parseDialectPostfix(Expression lhs, Cursor cur, ParseContext ctx) {
                if (!cur.consumeIf(TokenType.LBRACKET)) return MatchResult.notMatched();
                var index = ctx.parse(LiteralExpr.class, cur);
                cur.expect("Expected ]", TokenType.RBRACKET);
                return MatchResult.matched(ParseResult.ok(lhs.at(index.value())));
            }
        };
        var ctx = contextWithAtomicExprParsers();
        var cursor = Cursor.of("col[1][2] cast", ctx.identifierQuoting());

        var parsed = ctx.parse(new AtomicExprWrapper(parser), cursor);

        assertTrue(parsed.ok(), parsed::errorMessage);
        var cast = assertInstanceOf(CastExpr.class, parsed.value());
        assertEquals(col("col").at(1).at(2), cast.expr());
        assertTrue(cursor.match(TokenType.EOF));
    }

    @Test
    void dialectPostfixFailureIsReturnedWithoutSharedFallback() {
        var parser = new PostfixExprParser(new AtomicExprParser()) {
            @Override
            protected MatchResult<? extends Expression> parseDialectPostfix(Expression lhs, Cursor cur, ParseContext ctx) {
                return MatchResult.matched(ParseResult.error("Invalid dialect suffix", cur.fullPos()));
            }
        };
        var ctx = contextWithAtomicExprParsers();

        var parsed = ctx.parse(new AtomicExprWrapper(parser), "col cast");

        assertTrue(parsed.isError());
        assertTrue(parsed.errorMessage().contains("Invalid dialect suffix"));
    }

    @Test
    void parsesGroupedExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "(col)");

        assertTrue(result.ok());
        assertInstanceOf(ColumnExpr.class, result.value());
    }

    @Test
    void parsesUnaryMinusExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "-col");

        assertTrue(result.ok());
        assertInstanceOf(NegativeArithmeticExpr.class, result.value());
    }

    @Test
    void parsesPostfixChain() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "col cast sub slice");

        assertTrue(result.ok());
        var slice = assertInstanceOf(ArraySliceExpr.class, result.value());
        assertInstanceOf(ArraySubscriptExpr.class, slice.base());
    }

    @Test
    void parsesUnaryPlusExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "+col");

        assertTrue(result.ok());
        var expr = assertInstanceOf(UnaryOperatorExpr.class, result.value());
        assertEquals("+", expr.operator().text());
    }

    @Test
    void parsesFunctionExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "fn");

        assertTrue(result.ok());
        assertInstanceOf(FunctionExpr.class, result.value());
    }

    @Test
    void parsesSequenceValueExpressionBeforeFunctionFallback() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "seq");

        assertTrue(result.ok());
        assertInstanceOf(SequenceValueExpr.class, result.value());
    }

    @Test
    void parsesAnonymousParamExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "?");

        assertTrue(result.ok());
        assertInstanceOf(AnonymousParamExpr.class, result.value());
    }

    @Test
    void parsesQueryExpression() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, "subq");

        assertTrue(result.ok());
        assertInstanceOf(QueryExpr.class, result.value());
    }

    @Test
    void parsesRowExpressionWhenGroupedExpressionIsRejected() {
        var ctx = contextWithGroupedFallbackParsers();

        var result = ctx.parse(Expression.class, "(x)");

        assertTrue(result.ok(), () -> "error: " + result.errorMessage());
        assertInstanceOf(RowExpr.class, result.value());
    }

    @Test
    void errorsOnUnsupportedToken() {
        var ctx = contextWithAtomicExprParsers();

        var result = ctx.parse(Expression.class, ".");

        assertTrue(result.isError());
        assertTrue(Objects.requireNonNull(result.errorMessage()).contains("Unsupported expression token"));
    }

    @Test
    void parsesPatternExpressionsOnlyInsidePatternScope() {
        var ctx = contextWithAtomicExprParsers();

        assertInstanceOf(PatternEvaluationExpr.class,
            ctx.parse(PatternMeasure.class, "measure evaluation").value().expression());
        assertInstanceOf(ClassifierExpr.class,
            ctx.parse(PatternMeasure.class, "measure classifier").value().expression());
        assertInstanceOf(MatchNumberExpr.class,
            ctx.parse(PatternMeasure.class, "measure match_number").value().expression());
        assertInstanceOf(PatternNavigationExpr.class,
            ctx.parse(PatternMeasure.class, "measure navigation").value().expression());
        assertInstanceOf(PatternColumnExpr.class,
            ctx.parse(PatternMeasure.class, "measure pattern_column").value().expression());
    }

    @Test
    void recognizesPatternDefinitionAsPatternExpressionScope() {
        var ctx = contextWithAtomicExprParsers();

        var definition = ctx.parse(PatternDefinition.class, "definition col");

        assertTrue(definition.ok(), definition.errorMessage());
    }

    private static ParseContext contextWithAtomicExprParsers() {
        var repo = new DefaultParsersRepository()
            .register(Expression.class, new AtomicExprWrapper())
            .register(NegativeArithmeticExpr.class, new NegativeArithmeticExprParser())
            .register(UnaryOperatorExpr.class, new UnaryOperatorExprParser())
            .register(CaseExpr.class, new NoMatchParser<>(CaseExpr.class))
            .register(new CastExprParser())
            .registerPostfixHints(CastExpr.class)
            .register(ArrayExpr.class, new NoMatchParser<>(ArrayExpr.class))
            .register(SequenceValueExpr.class, new SequenceExprParser())
            .register(PriorExpr.class, new NoMatchParser<>(PriorExpr.class))
            .register(FunctionExpr.class, new FunctionExprParser())
            .register(AnonymousParamExpr.class, new AnonymousParamExprParser())
            .register(NamedParamExpr.class, new NoMatchParser<>(NamedParamExpr.class))
            .register(OrdinalParamExpr.class, new NoMatchParser<>(OrdinalParamExpr.class))
            .register(QueryExpr.class, new QueryExprParser())
            .register(RowExpr.class, new RowExprParser())
            .register(ColumnExpr.class, new ColumnExprParser())
            .register(LiteralExpr.class, new LiteralExprParser())
            .register(new ArraySubscriptExprParser())
            .register(new ArraySliceExprParser())
            .register(new NoMatchInfixParser<>(CollateExpr.class))
            .register(new NoMatchInfixParser<>(AtTimeZoneExpr.class))
            .registerPostfixHints(ArraySubscriptExpr.class)
            .registerPostfixHints(ArraySliceExpr.class)
            .registerPostfixHints(CollateExpr.class)
            .registerPostfixHints(AtTimeZoneExpr.class)
            .register(PatternEvaluationExpr.class, new MarkerExpressionParser<>(
                PatternEvaluationExpr.class, "evaluation", () -> finalValue(col("value"))))
            .register(ClassifierExpr.class, new MarkerExpressionParser<>(
                ClassifierExpr.class, "classifier", () -> classifier()))
            .register(MatchNumberExpr.class, new MarkerExpressionParser<>(
                MatchNumberExpr.class, "match_number", () -> matchNumber()))
            .register(PatternNavigationExpr.class, new MarkerExpressionParser<>(
                PatternNavigationExpr.class, "navigation", () -> prev(col("value"))))
            .register(PatternColumnExpr.class, new MarkerExpressionParser<>(
                PatternColumnExpr.class, "pattern_column", () -> patternColumn("A", "value")))
            .register(PatternMeasure.class, new PatternMeasureScopeParser())
            .register(PatternDefinition.class, new PatternDefinitionScopeParser());
        return TestSupport.context(repo);
    }

    private static ParseContext contextWithGroupedFallbackParsers() {
        var repo = new DefaultParsersRepository()
            .register(Expression.class, new GroupedFallbackExpressionParser())
            .register(CaseExpr.class, new NoMatchParser<>(CaseExpr.class))
            .register(new NoMatchInfixParser<>(CastExpr.class))
            .registerPostfixHints(CastExpr.class)
            .register(ArrayExpr.class, new NoMatchParser<>(ArrayExpr.class))
            .register(SequenceValueExpr.class, new NoMatchParser<>(SequenceValueExpr.class))
            .register(PriorExpr.class, new NoMatchParser<>(PriorExpr.class))
            .register(FunctionExpr.class, new NoMatchParser<>(FunctionExpr.class))
            .register(AnonymousParamExpr.class, new NoMatchParser<>(AnonymousParamExpr.class))
            .register(NamedParamExpr.class, new NoMatchParser<>(NamedParamExpr.class))
            .register(OrdinalParamExpr.class, new NoMatchParser<>(OrdinalParamExpr.class))
            .register(QueryExpr.class, new NoMatchParser<>(QueryExpr.class))
            .register(new NoMatchInfixParser<>(ArraySubscriptExpr.class))
            .register(new NoMatchInfixParser<>(ArraySliceExpr.class))
            .register(RowExpr.class, new RowExprParser())
            .register(ColumnExpr.class, new ColumnExprParser())
            .register(LiteralExpr.class, new LiteralExprParser())
            .register(new NoMatchInfixParser<>(CollateExpr.class))
            .register(new NoMatchInfixParser<>(AtTimeZoneExpr.class))
            .registerPostfixHints(ArraySubscriptExpr.class)
            .registerPostfixHints(ArraySliceExpr.class)
            .registerPostfixHints(CollateExpr.class)
            .registerPostfixHints(AtTimeZoneExpr.class);
        return TestSupport.context(repo);
    }

    private static final class AtomicExprWrapper implements Parser<Expression> {
        private final PostfixExprParser parser;

        private AtomicExprWrapper() {
            this(new PostfixExprParser(new AtomicExprParser()));
        }

        private AtomicExprWrapper(PostfixExprParser parser) {
            this.parser = parser;
        }

        @Override
        public ParseResult<? extends Expression> parse(Cursor cur, ParseContext ctx) {
            return parser.parse(cur, ctx);
        }

        @Override
        public Class<Expression> targetType() {
            return Expression.class;
        }
    }

    private static final class NegativeArithmeticExprParser implements Parser<NegativeArithmeticExpr> {
        @Override
        public ParseResult<? extends NegativeArithmeticExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected -", t -> t.type() == TokenType.OPERATOR && "-".equals(t.lexeme()));
            var inner = ctx.parse(Expression.class, cur);
            if (inner.isError()) {
                return ParseResult.error(inner);
            }
            return ParseResult.ok(NegativeArithmeticExpr.of(inner.value()));
        }

        @Override
        public Class<NegativeArithmeticExpr> targetType() {
            return NegativeArithmeticExpr.class;
        }
    }

    private static final class UnaryOperatorExprParser implements Parser<UnaryOperatorExpr> {
        @Override
        public ParseResult<? extends UnaryOperatorExpr> parse(Cursor cur, ParseContext ctx) {
            var op = cur.expect("Expected unary operator", TokenType.OPERATOR).lexeme();
            var token = cur.expect("Expected identifier", TokenType.IDENT);
            return ParseResult.ok(UnaryOperatorExpr.of(op, col(token.lexeme())));
        }

        @Override
        public Class<UnaryOperatorExpr> targetType() {
            return UnaryOperatorExpr.class;
        }
    }

    private static final class ColumnExprParser implements MatchableParser<ColumnExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT);
        }

        @Override
        public ParseResult<? extends ColumnExpr> parse(Cursor cur, ParseContext ctx) {
            var token = cur.expect("Expected identifier", TokenType.IDENT);
            return ParseResult.ok(col(token.lexeme()));
        }

        @Override
        public Class<ColumnExpr> targetType() {
            return ColumnExpr.class;
        }
    }

    private static final class LiteralExprParser implements MatchableParser<LiteralExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.NUMBER);
        }

        @Override
        public ParseResult<? extends LiteralExpr> parse(Cursor cur, ParseContext ctx) {
            var token = cur.expect("Expected number", TokenType.NUMBER);
            return ParseResult.ok(Expression.literal(Integer.parseInt(token.lexeme())));
        }

        @Override
        public Class<LiteralExpr> targetType() {
            return LiteralExpr.class;
        }
    }

    private static final class FunctionExprParser implements MatchableParser<FunctionExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && "fn".equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<? extends FunctionExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected function name", TokenType.IDENT);
            return ParseResult.ok(FunctionExpr.of(QualifiedName.of("fn"), java.util.List.of(), null, null, null, null, null));
        }

        @Override
        public Class<FunctionExpr> targetType() {
            return FunctionExpr.class;
        }
    }

    private static final class SequenceExprParser implements MatchableParser<SequenceValueExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && "seq".equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<? extends SequenceValueExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected sequence marker", TokenType.IDENT);
            return ParseResult.ok(SequenceValueExpr.of(QualifiedName.of("users_seq"), SequenceValueKind.NEXT_VALUE));
        }

        @Override
        public Class<SequenceValueExpr> targetType() {
            return SequenceValueExpr.class;
        }
    }

    private static final class AnonymousParamExprParser implements MatchableParser<AnonymousParamExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.QMARK);
        }

        @Override
        public ParseResult<? extends AnonymousParamExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected ?", TokenType.QMARK);
            return ParseResult.ok(AnonymousParamExpr.of());
        }

        @Override
        public Class<AnonymousParamExpr> targetType() {
            return AnonymousParamExpr.class;
        }
    }

    private static final class QueryExprParser implements MatchableParser<QueryExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && "subq".equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<? extends QueryExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected subquery marker", TokenType.IDENT);
            return ParseResult.ok(QueryExpr.of(Query.select(Expression.literal(1)).build()));
        }

        @Override
        public Class<QueryExpr> targetType() {
            return QueryExpr.class;
        }
    }

    private static final class RowExprParser implements MatchableParser<RowExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.LPAREN);
        }

        @Override
        public ParseResult<? extends RowExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected (", TokenType.LPAREN);
            var token = cur.expect("Expected row marker", TokenType.IDENT);
            cur.expect("Expected )", TokenType.RPAREN);
            return ParseResult.ok(RowExpr.of(List.of(col(token.lexeme()))));
        }

        @Override
        public Class<RowExpr> targetType() {
            return RowExpr.class;
        }
    }

    private static final class CastExprParser implements MatchableParser<CastExpr>, InfixParser<Expression, CastExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.CAST);
        }

        @Override
        public ParseResult<CastExpr> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            cur.expect("Expected cast marker", TokenType.CAST);
            var type = TypeName.of(QualifiedName.of(List.of("int")), null, List.of(), 0, TimeZoneSpec.NONE);
            return ParseResult.ok(CastExpr.of(lhs, type));
        }

        @Override
        public ParseResult<? extends CastExpr> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected CAST", TokenType.CAST);
            var type = TypeName.of(QualifiedName.of(List.of("int")), null, List.of(), 0, TimeZoneSpec.NONE);
            return ParseResult.ok(CastExpr.of(Expression.literal(1), type));
        }

        @Override
        public Class<CastExpr> targetType() {
            return CastExpr.class;
        }
    }

    private static final class ArraySubscriptExprParser implements MatchableParser<ArraySubscriptExpr>, InfixParser<Expression, ArraySubscriptExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && "sub".equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<ArraySubscriptExpr> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            cur.expect("Expected sub marker", TokenType.IDENT);
            return ParseResult.ok(ArraySubscriptExpr.of(lhs, Expression.literal(1)));
        }

        @Override
        public ParseResult<? extends ArraySubscriptExpr> parse(Cursor cur, ParseContext ctx) {
            return ParseResult.error("Unexpected array subscript parse", -1);
        }

        @Override
        public Class<ArraySubscriptExpr> targetType() {
            return ArraySubscriptExpr.class;
        }
    }

    private static final class ArraySliceExprParser implements MatchableParser<ArraySliceExpr>, InfixParser<Expression, ArraySliceExpr> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && "slice".equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<ArraySliceExpr> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            cur.expect("Expected slice marker", TokenType.IDENT);
            return ParseResult.ok(ArraySliceExpr.of(lhs, Expression.literal(1), Expression.literal(2)));
        }

        @Override
        public ParseResult<? extends ArraySliceExpr> parse(Cursor cur, ParseContext ctx) {
            return ParseResult.error("Unexpected array slice parse", -1);
        }

        @Override
        public Class<ArraySliceExpr> targetType() {
            return ArraySliceExpr.class;
        }
    }

    private static final class GroupedFallbackExpressionParser implements Parser<Expression> {
        @Override
        public ParseResult<? extends Expression> parse(Cursor cur, ParseContext ctx) {
            if (cur.match(TokenType.IDENT) && "x".equalsIgnoreCase(cur.peek().lexeme())) {
                throw new io.sqm.parser.core.ParserException("force grouped fallback", cur.fullPos());
            }
            return new AtomicExprParser().parse(cur, ctx);
        }

        @Override
        public Class<Expression> targetType() {
            return Expression.class;
        }
    }

    private static final class NoMatchParser<T extends Node> implements MatchableParser<T> {
        private final Class<T> type;

        private NoMatchParser(Class<T> type) {
            this.type = type;
        }

        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return false;
        }

        @Override
        public ParseResult<? extends T> parse(Cursor cur, ParseContext ctx) {
            return ParseResult.error("No match for " + type.getSimpleName(), -1);
        }

        @Override
        public Class<T> targetType() {
            return type;
        }
    }

    private static final class NoMatchInfixParser<T extends Node> implements MatchableParser<T>, InfixParser<Expression, T> {
        private final Class<T> type;

        private NoMatchInfixParser(Class<T> type) {
            this.type = type;
        }

        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return false;
        }

        @Override
        public ParseResult<? extends T> parse(Cursor cur, ParseContext ctx) {
            return ParseResult.error("No match for " + type.getSimpleName(), -1);
        }

        @Override
        public ParseResult<T> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            return ParseResult.error("No infix match for " + type.getSimpleName(), -1);
        }

        @Override
        public Class<T> targetType() {
            return type;
        }
    }

    private static final class MarkerExpressionParser<T extends Expression> implements MatchableParser<T> {
        private final Class<T> type;
        private final String marker;
        private final Supplier<T> factory;

        private MarkerExpressionParser(Class<T> type, String marker, Supplier<T> factory) {
            this.type = type;
            this.marker = marker;
            this.factory = factory;
        }

        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT) && marker.equalsIgnoreCase(cur.peek().lexeme());
        }

        @Override
        public ParseResult<? extends T> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected " + marker, TokenType.IDENT);
            return ParseResult.ok(factory.get());
        }

        @Override
        public Class<T> targetType() {
            return type;
        }
    }

    private static final class PatternMeasureScopeParser implements Parser<PatternMeasure> {
        @Override
        public ParseResult<? extends PatternMeasure> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected measure marker", TokenType.IDENT);
            var expression = ctx.parse(Expression.class, cur);
            return expression.isError()
                ? ParseResult.error(expression)
                : ParseResult.ok(PatternMeasure.of(expression.value(), id("measure_value")));
        }

        @Override
        public Class<PatternMeasure> targetType() {
            return PatternMeasure.class;
        }
    }

    private static final class PatternDefinitionScopeParser implements Parser<PatternDefinition> {
        @Override
        public ParseResult<? extends PatternDefinition> parse(Cursor cur, ParseContext ctx) {
            cur.expect("Expected definition marker", TokenType.IDENT);
            var expression = ctx.parse(Expression.class, cur);
            return expression.isError()
                ? ParseResult.error(expression)
                : ParseResult.ok(PatternDefinition.of(id("A"), col("accepted").eq(1)));
        }

        @Override
        public Class<PatternDefinition> targetType() {
            return PatternDefinition.class;
        }
    }
}




