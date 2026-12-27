package io.sqm.render.postgresql;

import io.sqm.core.SelectQuery;
import io.sqm.core.StatementHint;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

/**
 * Renders PostgreSQL SELECT statements with optional pg_hint_plan comments.
 */
public final class SelectQueryRenderer extends io.sqm.render.ansi.SelectQueryRenderer {
    /**
     * Creates a PostgreSQL SELECT renderer.
     */
    public SelectQueryRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void renderAfterSelectKeyword(SelectQuery query, RenderContext context, SqlWriter writer) {
        context.renderHints(query.hints(), writer, hints -> context.renderList(StatementHint.class, hints, writer));
    }
}
