package io.sqm.render.postgresql;

import io.sqm.core.ExpressionHintArg;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.core.postgresql.dialect.PostgresHintSyntax;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

/**
 * Handles a numeric or boolean pg_hint_plan literal.
 */
public final class ExpressionHintArgRenderer extends io.sqm.render.ansi.ExpressionHintArgRenderer {
    /**
     * Creates the PostgreSQL hint argument renderer.
     */
    public ExpressionHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(ExpressionHintArg arg, RenderContext context, SqlWriter writer) {
        if (!PostgresHintSyntax.isWord(arg)) {
            throw new UnsupportedDialectFeatureException("pg_hint_plan argument", context.dialect().name());
        }
        super.render(arg, context, writer);
    }
}
