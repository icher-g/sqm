package io.sqm.render.ansi;

import io.sqm.core.*;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

/**
 * Renders the body of a statement optimizer hint for dialects supporting hint comments.
 */
public class StatementHintRenderer implements HintRenderer<StatementHint> {
    /**
     * Creates a statement hint renderer.
     */
    public StatementHintRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> targetType() {
        return StatementHint.class;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(StatementHint hint, RenderContext ctx, SqlWriter writer) {
        if (!ctx.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            throw new UnsupportedDialectFeatureException("optimizer hint comments", ctx.dialect().name());
        }

        writer.append(hint.name().value());
        if (hint.args().isEmpty()) {
            return;
        }
        writer.append("(").comma(hint.args()).append(")");
    }
}
