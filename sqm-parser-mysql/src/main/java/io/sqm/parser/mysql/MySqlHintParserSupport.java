package io.sqm.parser.mysql;

import io.sqm.core.ExpressionHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.Identifier;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QualifiedNameHintArg;
import io.sqm.core.StatementHint;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.Token;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Shared parsing helpers for MySQL optimizer hint comments and table hints.
 */
final class MySqlHintParserSupport {
    private MySqlHintParserSupport() {
    }

    static List<StatementHint> parseCommentHints(String text, ParseContext ctx) {
        var cur = Cursor.of(text, ctx.identifierQuoting());
        var hints = new ArrayList<StatementHint>();
        while (!cur.isEof()) {
            var name = cur.expect("Expected hint name", MySqlHintParserSupport::isHintNameToken).lexeme();
            var args = new ArrayList<HintArg>();
            if (cur.consumeIf(TokenType.LPAREN)) {
                while (!cur.match(TokenType.RPAREN)) {
                    args.add(parseArg(cur, ctx));
                    cur.consumeIf(TokenType.COMMA);
                }
                cur.expect("Expected ) after hint arguments", TokenType.RPAREN);
            }
            hints.add(StatementHint.of(Identifier.of(name), args));
        }
        return List.copyOf(hints);
    }

    static String indexHintName(String typeKeyword, String scopeKeyword) {
        var suffix = "";
        if (scopeKeyword != null && !scopeKeyword.isEmpty()) {
            suffix = switch (scopeKeyword) {
                case "JOIN" -> "_FOR_JOIN";
                case "ORDER_BY" -> "_FOR_ORDER_BY";
                case "GROUP_BY" -> "_FOR_GROUP_BY";
                default -> throw new IllegalArgumentException("Unsupported index-hint scope " + scopeKeyword);
            };
        }
        return typeKeyword + "_INDEX" + suffix;
    }

    private static boolean isHintNameToken(Token token) {
        return token.type() == TokenType.IDENT;
    }

    private static HintArg parseArg(Cursor cur, ParseContext ctx) {
        var token = cur.peek();
        int mark = cur.mark();
        if (token.type() == TokenType.NUMBER || token.type() == TokenType.STRING) {
            cur.advance();
            if (cur.match(TokenType.COMMA) || cur.match(TokenType.RPAREN) || cur.match(TokenType.IDENT)) {
                int end = cur.mark();
                cur.restore(mark);
                return parseArg(ExpressionHintArg.class, cur.advance(end), ctx);
            }
            cur.restore(mark);
        }
        if (token.type() == TokenType.IDENT) {
            cur.advance();
            boolean qualified = false;
            while (cur.consumeIf(TokenType.DOT)) {
                cur.expect("Expected identifier after . in hint argument", TokenType.IDENT);
                qualified = true;
            }
            if (cur.match(TokenType.COMMA) || cur.match(TokenType.RPAREN) || cur.match(TokenType.IDENT) || cur.match(TokenType.NUMBER) || cur.match(TokenType.STRING)) {
                int end = cur.mark();
                cur.restore(mark);
                var argument = cur.advance(end);
                return qualified
                    ? parseArg(QualifiedNameHintArg.class, argument, ctx)
                    : parseArg(IdentifierHintArg.class, argument, ctx);
            }
            cur.restore(mark);
        }

        int end = cur.find(Set.of(TokenType.COMMA, TokenType.RPAREN));
        if (end == cur.size()) {
            throw new IllegalArgumentException("Expected hint argument");
        }
        var exprCursor = cur.advance(end);
        var expression = ctx.parse(ExpressionHintArg.class, exprCursor);
        if (!expression.isError()) {
            return expression.value();
        }
        exprCursor.restore(0);
        var word = new Token(TokenType.IDENT, stringify(exprCursor), token.pos());
        return parseArg(IdentifierHintArg.class, new Cursor(List.of(word)), ctx);
    }

    private static <T extends HintArg> T parseArg(Class<T> type, Cursor cursor, ParseContext ctx) {
        var result = ctx.parse(type, cursor);
        if (result.isError()) {
            throw new IllegalArgumentException(result.errorMessage());
        }
        return result.value();
    }

    private static String stringify(Cursor cur) {
        var sb = new StringBuilder();
        while (!cur.isEof()) {
            sb.append(cur.advance().lexeme());
        }
        return sb.toString();
    }
}
