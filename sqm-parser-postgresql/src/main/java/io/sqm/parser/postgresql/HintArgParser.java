package io.sqm.parser.postgresql;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Dispatches pg_hint_plan words and argument groups to their registered parsers.
 */
public final class HintArgParser implements Parser<HintArg> {
    /**
     * Creates the PostgreSQL hint argument dispatcher.
     */
    public HintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<? extends HintArg> parse(Cursor cursor, ParseContext context) {
        if (cursor.match(TokenType.LPAREN)) {
            return context.parse(GroupedHintArg.class, cursor);
        }
        return context.parse(IdentifierHintArg.class, cursor);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<HintArg> targetType() {
        return HintArg.class;
    }
}
