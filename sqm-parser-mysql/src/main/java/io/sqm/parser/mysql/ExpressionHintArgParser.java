package io.sqm.parser.mysql;

import io.sqm.core.Expression;
import io.sqm.core.ExpressionHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;

import java.math.BigDecimal;

/**
 * Parses MySQL hint expressions while preserving standalone numeric literals.
 */
public final class ExpressionHintArgParser extends io.sqm.parser.ansi.ExpressionHintArgParser {
    /**
     * Creates a parser for MySQL hint expressions.
     */
    public ExpressionHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<ExpressionHintArg> parse(Cursor cursor, ParseContext context) {
        if (cursor.match(TokenType.NUMBER) && cursor.match(TokenType.EOF, 1)) {
            var text = cursor.advance().lexeme();
            if (text.matches("-?\\d+")) {
                try {
                    return ParseResult.ok(ExpressionHintArg.of(Expression.literal(Long.parseLong(text))));
                } catch (NumberFormatException ignored) {
                    // Use an arbitrary-precision literal for integers outside the long range.
                }
            }
            return ParseResult.ok(ExpressionHintArg.of(Expression.literal(new BigDecimal(text))));
        }
        return super.parse(cursor, context);
    }
}
