package io.sqm.render.ansi;

import io.sqm.core.TableHint;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

/**
 * ANSI renderer for unsupported native table hints.
 */
public class TableHintRenderer implements HintRenderer<TableHint> {
    /**
     * Creates an ANSI table hint renderer.
     */
    public TableHintRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<TableHint> targetType() {
        return TableHint.class;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(TableHint hint, RenderContext ctx, SqlWriter writer) {
        throw new UnsupportedDialectFeatureException("table hints", ctx.dialect().name());
    }
}
