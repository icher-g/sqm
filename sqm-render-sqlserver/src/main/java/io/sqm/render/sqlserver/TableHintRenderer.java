package io.sqm.render.sqlserver;

import io.sqm.core.TableHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

/**
 * Renders the body of a SQL Server table lock hint.
 */
public class TableHintRenderer implements HintRenderer<TableHint> {
    static final TableHintRenderer DEFAULT = new TableHintRenderer();

    /**
     * Creates a SQL Server table hint renderer.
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
        var name = hint.name().value();
        switch (name) {
            case "NOLOCK", "UPDLOCK", "HOLDLOCK" -> {
                if (!ctx.dialect().capabilities().supports(SqlFeature.TABLE_LOCK_HINT)) {
                    throw new UnsupportedDialectFeatureException("SQL Server table hints", ctx.dialect().name());
                }
                writer.append(name);
            }
            default -> throw new UnsupportedDialectFeatureException("table hints", ctx.dialect().name());
        }
    }
}
