package io.sqm.parser.ansi;

import io.sqm.core.StatementHint;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Rejects statement hints in the ANSI parser.
 */
public final class StatementHintParser implements Parser<StatementHint> {
    /**
     * Creates the ANSI statement hint parser.
     */
    public StatementHintParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<StatementHint> parse(Cursor cursor, ParseContext context) {
        return ParseResult.error("Statement hints are not supported by ANSI SQL", cursor.fullPos());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> targetType() {
        return StatementHint.class;
    }
}
