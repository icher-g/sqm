package io.sqm.parser.postgresql;

import io.sqm.core.SelectQueryBuilder;
import io.sqm.core.StatementHint;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;

import static io.sqm.parser.spi.ParseResult.error;
import static io.sqm.parser.spi.ParseResult.ok;

/**
 * Parses PostgreSQL SELECT statements with optional pg_hint_plan comments.
 */
public final class SelectQueryParser extends io.sqm.parser.ansi.SelectQueryParser {
    /**
     * Creates a PostgreSQL SELECT parser.
     */
    public SelectQueryParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected ParseResult<Void> parseBeforeSelectKeyword(Cursor cursor, ParseContext context, SelectQueryBuilder query) {
        if (!cursor.match(TokenType.COMMENT_HINT)) {
            return ok(null);
        }
        var hints = context.parseList(StatementHint.class, cursor);
        if (hints.isError()) {
            return error(hints);
        }
        if (cursor.match(TokenType.SELECT) && cursor.match(TokenType.COMMENT_HINT, 1)) {
            return error("Expected only one pg_hint_plan comment for SELECT", cursor.peek(1).pos());
        }
        query.hints(hints.value());
        return ok(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected ParseResult<Void> parseAfterSelectKeyword(Cursor cursor, ParseContext context, SelectQueryBuilder query) {
        if (!cursor.match(TokenType.COMMENT_HINT)) {
            return ok(null);
        }
        var hints = context.parseList(StatementHint.class, cursor);
        if (hints.isError()) {
            return error(hints);
        }
        if (cursor.match(TokenType.COMMENT_HINT)) {
            return error("Expected only one pg_hint_plan comment for SELECT", cursor.fullPos());
        }
        query.hints(hints.value());
        return ok(null);
    }
}
