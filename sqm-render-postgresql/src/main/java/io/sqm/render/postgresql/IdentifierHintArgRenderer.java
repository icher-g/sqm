package io.sqm.render.postgresql;

import io.sqm.core.IdentifierHintArg;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.core.postgresql.dialect.PostgresHintSyntax;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

/**
 * Handles a pg_hint_plan word.
 */
public final class IdentifierHintArgRenderer extends io.sqm.render.ansi.IdentifierHintArgRenderer {
    /**
     * Creates the PostgreSQL hint argument renderer.
     */
    public IdentifierHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(IdentifierHintArg arg, RenderContext context, SqlWriter writer) {
        if (!PostgresHintSyntax.isWord(arg)) {
            throw new UnsupportedDialectFeatureException("pg_hint_plan argument", context.dialect().name());
        }
        super.render(arg, context, writer);
    }
}
