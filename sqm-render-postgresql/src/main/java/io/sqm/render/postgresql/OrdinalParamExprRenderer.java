package io.sqm.render.postgresql;

import io.sqm.core.OrdinalParamExpr;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Renders PostgreSQL ordinal parameters in native {@code $n} form.
 */
public final class OrdinalParamExprRenderer implements Renderer<OrdinalParamExpr> {
    /**
     * Creates an ordinal parameter renderer for use with PostgreSQL renderer overrides.
     */
    public OrdinalParamExprRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(OrdinalParamExpr node, RenderContext ctx, SqlWriter w) {
        int index = node.index();
        if (index < 1) {
            throw new IllegalArgumentException("PostgreSQL parameter ordinal must be positive: " + index);
        }
        w.append("$" + index);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<OrdinalParamExpr> targetType() {
        return OrdinalParamExpr.class;
    }
}
