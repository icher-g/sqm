package io.sqm.render.postgresql;

import io.sqm.core.QualifiedNameHintArg;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

/**
 * Handles an unsupported qualified name in pg_hint_plan.
 */
public final class QualifiedNameHintArgRenderer extends io.sqm.render.ansi.QualifiedNameHintArgRenderer {
    /**
     * Creates the PostgreSQL hint argument renderer.
     */
    public QualifiedNameHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(QualifiedNameHintArg arg, RenderContext context, SqlWriter writer) {
        throw new UnsupportedDialectFeatureException("qualified pg_hint_plan argument", context.dialect().name());
    }
}
