package io.sqm.render.ansi;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Rejects grouped hint arguments in ANSI SQL.
 */
public final class GroupedHintArgRenderer implements Renderer<GroupedHintArg> {
    /**
     * Creates the ANSI grouped hint argument renderer.
     */
    public GroupedHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GroupedHintArg arg, RenderContext context, SqlWriter writer) {
        throw new UnsupportedDialectFeatureException("grouped hint arguments", context.dialect().name());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<GroupedHintArg> targetType() {
        return GroupedHintArg.class;
    }
}
