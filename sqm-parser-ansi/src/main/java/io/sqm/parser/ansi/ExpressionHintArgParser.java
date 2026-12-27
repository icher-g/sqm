package io.sqm.parser.ansi;

import io.sqm.core.Expression;
import io.sqm.core.ExpressionHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Parses an expression-valued hint argument.
 */
public class ExpressionHintArgParser implements Parser<ExpressionHintArg> {
    /**
     * Creates a parser for an expression-valued hint argument.
     */
    public ExpressionHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<ExpressionHintArg> parse(Cursor cursor, ParseContext context) {
        var expression = context.parse(Expression.class, cursor);
        if (expression.isError()) {
            return ParseResult.error(expression);
        }
        return ParseResult.ok(ExpressionHintArg.of(expression.value()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<ExpressionHintArg> targetType() {
        return ExpressionHintArg.class;
    }
}
