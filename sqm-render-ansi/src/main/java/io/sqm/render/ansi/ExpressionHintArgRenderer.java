package io.sqm.render.ansi;

import io.sqm.core.ExpressionHintArg;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Renders an expression-valued hint argument.
 */
public class ExpressionHintArgRenderer implements Renderer<ExpressionHintArg> {
    /**
     * Creates a renderer for an expression-valued hint argument.
     */
    public ExpressionHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(ExpressionHintArg arg, RenderContext context, SqlWriter writer) {
        context.render(arg.value(), writer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<ExpressionHintArg> targetType() {
        return ExpressionHintArg.class;
    }
}
