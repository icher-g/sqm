package io.sqm.render.postgresql;

import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.ListRenderer;
import io.sqm.render.spi.RenderContext;

import java.util.List;

/**
 * Renders PostgreSQL statement hints in a single pg_hint_plan comment.
 */
public final class StatementHintListRenderer implements ListRenderer<StatementHint> {
    /**
     * Creates a renderer for pg_hint_plan hint lists.
     */
    public StatementHintListRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(List<StatementHint> hints, RenderContext context, SqlWriter writer) {
        if (hints.isEmpty()) {
            return;
        }
        if (!context.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            throw new UnsupportedDialectFeatureException("pg_hint_plan comments", context.dialect().name());
        }

        writer.space().append("/*+");
        for (var hint : hints) {
            writer.space();
            context.render(hint, writer);
        }
        writer.space().append("*/");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> elementType() {
        return StatementHint.class;
    }
}
