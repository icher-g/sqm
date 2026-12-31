package io.sqm.parser;

import io.sqm.core.ExprSelectItem;
import io.sqm.core.Expression;
import io.sqm.core.Node;
import io.sqm.core.SelectItem;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.Token;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;

import static io.sqm.dsl.Dsl.lit;
import static org.junit.jupiter.api.Assertions.*;

class ParseContextTest {

    @Test
    void parseListResolvesTheRegisteredItemParserOncePerNonemptyList() {
        var repository = new DefaultParsersRepository() {
            private int itemLookups;

            @Override
            public <T extends Node> Parser<T> get(Class<T> type) {
                if (type == Expression.class) {
                    itemLookups++;
                }
                return super.get(type);
            }
        };
        var item = new SingleTokenExpressionParser();
        repository.register(item);
        repository.registerListParser(new ExpressionListParser(item, false));
        var context = TestSupport.context(repository);

        var commaList = context.parseList(Expression.class, Cursor.of("(a,b)", context.identifierQuoting()));
        assertTrue(commaList.ok(), commaList.errorMessage());
        assertEquals(List.of(lit(1), lit(1)), commaList.value());
        assertEquals(1, repository.itemLookups);

        repository.registerListParser(new ExpressionListParser(item, true));
        var spaceList = context.parseList(Expression.class, Cursor.of("(a b)", context.identifierQuoting()));
        assertTrue(spaceList.ok(), spaceList.errorMessage());
        assertEquals(commaList.value(), spaceList.value());
        assertEquals(2, repository.itemLookups);

        var emptyList = context.parseList(Expression.class, Cursor.of("()", context.identifierQuoting()));
        assertTrue(emptyList.ok(), emptyList.errorMessage());
        assertTrue(emptyList.value().isEmpty());
        assertEquals(2, repository.itemLookups);
        assertTrue(context.callstack().isEmpty());
    }

    @Test
    void parseListReportsMissingParsersAndPreservesSyntaxErrorPositions() {
        var repository = new DefaultParsersRepository();
        var context = TestSupport.context(repository);
        var missing = context.parseList(Expression.class, Cursor.of("(a)", context.identifierQuoting()));
        assertTrue(Objects.requireNonNull(missing.errorMessage()).contains("No list parser registered"));

        var item = new SingleTokenExpressionParser();
        repository.registerListParser(new ExpressionListParser(item, false));
        var missingItem = context.parseList(Expression.class, Cursor.of("(a,b)", context.identifierQuoting()));
        assertEquals("No handler registered for entity=" + Expression.class.getName(), missingItem.errorMessage());

        repository.register(item);
        var malformed = context.parseList(Expression.class, Cursor.of("a", context.identifierQuoting()));
        assertEquals("Expected '(' at 0", malformed.errorMessage());
        var malformedItem = context.parseList(Expression.class, Cursor.of("(a,1)", context.identifierQuoting()));
        assertEquals("Expected identifier at 3", malformedItem.errorMessage());
        assertTrue(context.callstack().isEmpty());
    }

    @Test
    void parseRejectsBlankSpec() {
        var ctx = TestSupport.context(new DefaultParsersRepository());

        assertTrue(ctx.parse(Expression.class, " ").isError());
        assertTrue(ctx.parse(Expression.class, "\t").isError());
    }

    @Test
    void parseErrorsWhenParserMissing() {
        var ctx = TestSupport.context(new DefaultParsersRepository());

        assertTrue(ctx.parse(Expression.class, "x").isError());
    }

    @Test
    void parseFinalizesAndDetectsTrailingTokens() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new SingleTokenExpressionParser());
        var ctx = TestSupport.context(repo);

        var result = ctx.parse(Expression.class, "a b");
        assertTrue(result.isError());
    }

    @Test
    void parseFinalizationDoesNotTreatSemicolonAsExpressionTerminator() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new SingleTokenExpressionParser());
        var ctx = TestSupport.context(repo);

        var result = ctx.parse(Expression.class, "a;");
        assertTrue(result.isError());
        assertEquals("Expected EOF but found: ; at 1", result.errorMessage());
    }

    @Test
    void parseIfMatchReturnsMatchedErrorForNonMatchableParser() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new SingleTokenExpressionParser());
        var ctx = TestSupport.context(repo);

        var cur = Cursor.of("x", ctx.identifierQuoting());
        var match = ctx.parseIfMatch(Expression.class, cur);

        assertTrue(match.match());
        assertTrue(match.result().isError());
    }

    @Test
    void parseIfMatchReturnsNotMatchedWithoutConsuming() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new NeverMatchExpressionParser());
        var ctx = TestSupport.context(repo);

        var cur = Cursor.of("x", ctx.identifierQuoting());
        var before = cur.peek().lexeme();
        var match = ctx.parseIfMatch(Expression.class, cur);

        assertFalse(match.match());
        assertEquals(before, cur.peek().lexeme());
    }

    @Test
    void parseIfMatchInfixSupportsMatchableInfixParser() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new InfixExpressionParser());
        var ctx = TestSupport.context(repo);

        var cur = Cursor.of("x", ctx.identifierQuoting());
        var lhs = Expression.literal(1);
        var match = ctx.parseIfMatch(Expression.class, lhs, cur);

        assertTrue(match.match());
        assertTrue(match.result().ok());
        assertTrue(cur.isEof());
    }

    @Test
    void optionalInfixMatchSkipsAnUnregisteredParser() {
        var ctx = TestSupport.context(new DefaultParsersRepository());
        var cur = Cursor.of("x", ctx.identifierQuoting());

        assertFalse(ctx.parseIfRegisteredAndMatch(Expression.class, lit(1), cur).match());
        var required = ctx.parseIfMatch(Expression.class, lit(1), cur);

        assertTrue(required.match());
        assertTrue(required.result().isError());
        assertEquals("x", cur.peek().lexeme());
        assertTrue(ctx.callstack().isEmpty());
    }

    @Test
    void optionalInfixMatchReportsAnIncompatibleRegisteredParser() {
        var repo = new DefaultParsersRepository().register(new SingleTokenExpressionParser());
        var ctx = TestSupport.context(repo);
        var cur = Cursor.of("x", ctx.identifierQuoting());

        var match = ctx.parseIfRegisteredAndMatch(Expression.class, lit(1), cur);

        assertTrue(match.match());
        assertTrue(match.result().isError());
        assertEquals("x", cur.peek().lexeme());
        assertTrue(ctx.callstack().isEmpty());
    }

    @Test
    void parseInfixErrorsWhenParserDoesNotSupportInfix() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new SingleTokenExpressionParser());
        var ctx = TestSupport.context(repo);

        var cur = Cursor.of("x", ctx.identifierQuoting());
        var result = ctx.parse(Expression.class, Expression.literal(1), cur);

        assertTrue(result.isError());
    }

    @Test
    void parseEnclosedParsesParenthesizedExpression() {
        var repo = new DefaultParsersRepository();
        repo.register(Expression.class, new SingleTokenExpressionParser());
        repo.register(SelectItem.class, new EnclosedSelectItemParser());
        var ctx = TestSupport.context(repo);

        var result = ctx.parse(SelectItem.class, "(x)");
        assertTrue(result.ok());
        assertInstanceOf(ExprSelectItem.class, result.value());
    }

    @Test
    void operatorPolicy_is_available_from_context() {
        var ctx = TestSupport.context(new DefaultParsersRepository());

        var generic = ctx.operatorPolicy().isGenericBinaryOperator(new Token(TokenType.OPERATOR, "||", 0));
        var arithmetic = ctx.operatorPolicy().isGenericBinaryOperator(new Token(TokenType.OPERATOR, "+", 0));

        assertTrue(generic);
        assertFalse(arithmetic);
    }

    private static final class SingleTokenExpressionParser implements Parser<Expression> {
        @Override
        public ParseResult<? extends Expression> parse(Cursor cur, ParseContext ctx) {
            assertSame(Expression.class, ctx.callstack().peek());
            cur.expect("Expected identifier", TokenType.IDENT);
            return ParseResult.ok(Expression.literal(1));
        }

        @Override
        public Class<Expression> targetType() {
            return Expression.class;
        }
    }

    private record ExpressionListParser(Parser<Expression> item, boolean whitespace) implements ListParser<Expression> {
        @Override
        public Class<Expression> elementType() {
            return Expression.class;
        }

        @Override
        public ParseResult<List<Expression>> parse(Cursor cursor, ParseContext context) {
            cursor.expect("Expected '('", TokenType.LPAREN);
            ParseResult<List<Expression>> result = whitespace
                ? item.parseItems(Expression.class, cursor, context, TokenType.RPAREN)
                : item.parseItems(Expression.class, cursor, context);
            if (result.ok()) {
                cursor.expect("Expected ')'", TokenType.RPAREN);
            }
            return result;
        }
    }

    private static final class NeverMatchExpressionParser implements MatchableParser<Expression> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return false;
        }

        @Override
        public ParseResult<? extends Expression> parse(Cursor cur, ParseContext ctx) {
            throw new AssertionError("parse must not be called when match is false");
        }

        @Override
        public Class<Expression> targetType() {
            return Expression.class;
        }
    }

    private static final class InfixExpressionParser implements MatchableParser<Expression>, InfixParser<Expression, Expression> {
        @Override
        public boolean match(Cursor cur, ParseContext ctx) {
            return cur.match(TokenType.IDENT);
        }

        @Override
        public ParseResult<? extends Expression> parse(Cursor cur, ParseContext ctx) {
            throw new AssertionError("Direct parse not used in this test");
        }

        @Override
        public ParseResult<Expression> parse(Expression lhs, Cursor cur, ParseContext ctx) {
            cur.advance();
            return ParseResult.ok(Expression.literal(2));
        }

        @Override
        public Class<Expression> targetType() {
            return Expression.class;
        }
    }

    private static final class EnclosedSelectItemParser implements Parser<SelectItem> {
        @Override
        public ParseResult<? extends SelectItem> parse(Cursor cur, ParseContext ctx) {
            var expr = ctx.parseEnclosed(Expression.class, cur);
            if (expr.isError()) {
                return ParseResult.error(expr);
            }
            return ParseResult.ok(ExprSelectItem.of(expr.value()));
        }

        @Override
        public Class<SelectItem> targetType() {
            return SelectItem.class;
        }
    }
}
