package io.sqm.render.ansi;

import io.sqm.core.QualifiedNameHintArg;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Renders a qualified-name hint argument.
 */
public class QualifiedNameHintArgRenderer implements Renderer<QualifiedNameHintArg> {
    /**
     * Creates a renderer for a qualified-name hint argument.
     */
    public QualifiedNameHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(QualifiedNameHintArg arg, RenderContext context, SqlWriter writer) {
        writer.append(String.join(".", arg.value().values()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<QualifiedNameHintArg> targetType() {
        return QualifiedNameHintArg.class;
    }
}
