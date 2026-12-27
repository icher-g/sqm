package io.sqm.parser.ansi;

import io.sqm.core.GroupedHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Rejects grouped hint arguments in the ANSI parser.
 */
public final class GroupedHintArgParser implements Parser<GroupedHintArg> {
    /**
     * Creates the ANSI grouped hint argument parser.
     */
    public GroupedHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<GroupedHintArg> parse(Cursor cursor, ParseContext context) {
        return ParseResult.error("Grouped hint arguments are not supported by ANSI SQL", cursor.fullPos());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<GroupedHintArg> targetType() {
        return GroupedHintArg.class;
    }
}
