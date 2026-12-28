package io.sqm.render.mysql;

import io.sqm.core.TableHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.defaults.DefaultSqlWriter;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

import java.util.List;

/**
 * Renders an individual MySQL index hint.
 */
public class TableHintRenderer implements HintRenderer<TableHint> {
    /**
     * Creates a MySQL table hint renderer.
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
        if (!MySqlHintRenderSupport.isIndexHint(hint)) {
            throw new UnsupportedDialectFeatureException("table hints", ctx.dialect().name());
        }
        if (!ctx.dialect().capabilities().supports(SqlFeature.TABLE_INDEX_HINT)) {
            throw new UnsupportedDialectFeatureException("table index hints", ctx.dialect().name());
        }

        writer.append(MySqlHintRenderSupport.indexHintKeyword(hint)).space().append("INDEX");
        var scope = MySqlHintRenderSupport.indexHintScope(hint);
        if (scope != null) {
            writer.space().append("FOR").space().append(scope);
        }
        var arguments = new DefaultSqlWriter(new IndexHintRenderContext(ctx.dialect()));
        arguments.comma(hint.args());
        writer.space().append("(").append(arguments.toText(List.of()).sql()).append(")");
    }
}
