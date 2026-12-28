package io.sqm.render.postgresql;

import io.sqm.core.*;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.core.postgresql.dialect.PostgresHintSyntax;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

/**
 * Renders an individual pg_hint_plan hint.
 */
public final class StatementHintRenderer implements HintRenderer<StatementHint> {
    /**
     * Creates a pg_hint_plan statement hint renderer.
     */
    public StatementHintRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(StatementHint hint, RenderContext context, SqlWriter writer) {
        if (!context.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)
            || hint.name().quoted() || !PostgresHintSyntax.isHintName(hint.name().value())) {
            throw new UnsupportedDialectFeatureException("pg_hint_plan hint " + hint.name().value(), context.dialect().name());
        }

        writer.append(hint.name().value()).append("(");
        renderItems(hint.args(), " ", writer);
        writer.append(")");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> targetType() {
        return StatementHint.class;
    }
}
