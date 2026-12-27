package io.sqm.render.mysql;

import io.sqm.core.IdentifierHintArg;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

/**
 * Applies MySQL identifier quoting to index hint arguments.
 */
public class IdentifierHintArgRenderer extends io.sqm.render.ansi.IdentifierHintArgRenderer {
    /**
     * Creates the MySQL identifier hint argument renderer.
     */
    public IdentifierHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(IdentifierHintArg arg, RenderContext context, SqlWriter writer) {
        var identifier = arg.value();
        if (context instanceof IndexHintRenderContext && !identifier.quoted()) {
            writer.append(context.dialect().quoter().quoteIfNeeded(identifier.value()));
            return;
        }
        super.render(arg, context, writer);
    }
}
