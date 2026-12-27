package io.sqm.parser.postgresql;

import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.spi.ListParser;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;

import java.util.ArrayList;
import java.util.List;

import static io.sqm.parser.spi.ParseResult.error;
import static io.sqm.parser.spi.ParseResult.ok;

/**
 * Parses a pg_hint_plan comment containing one or more statement hints.
 */
public final class StatementHintListParser implements ListParser<StatementHint> {
    /**
     * Creates a PostgreSQL statement hint list parser.
     */
    public StatementHintListParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<List<StatementHint>> parse(Cursor cursor, ParseContext context) {
        if (!context.capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            return error("pg_hint_plan comments are not supported by this dialect", cursor.fullPos());
        }

        int commentPos = cursor.fullPos();
        var hintCursor = cursor.readHintCommentWords();
        var hints = new ArrayList<StatementHint>();
        while (!hintCursor.isEof()) {
            var hint = context.parse(StatementHint.class, hintCursor);
            if (hint.isError()) {
                return error(hint);
            }
            hints.add(hint.value());
        }
        if (hints.isEmpty()) {
            return error("Expected at least one pg_hint_plan hint", commentPos);
        }
        return ok(hints);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> elementType() {
        return StatementHint.class;
    }
}
