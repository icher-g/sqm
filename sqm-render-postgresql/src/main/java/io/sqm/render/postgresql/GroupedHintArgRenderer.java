package io.sqm.render.postgresql;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Renders a parenthesized group of pg_hint_plan arguments.
 */
public final class GroupedHintArgRenderer implements Renderer<GroupedHintArg> {
    /**
     * Creates a pg_hint_plan argument group renderer.
     */
    public GroupedHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GroupedHintArg arg, RenderContext context, SqlWriter writer) {
        if (!context.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            throw new UnsupportedDialectFeatureException("pg_hint_plan argument group", context.dialect().name());
        }
        writer.append("(");
        renderItems(arg.args(), " ", writer);
        writer.append(")");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<GroupedHintArg> targetType() {
        return GroupedHintArg.class;
    }
}
