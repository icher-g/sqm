package io.sqm.render.ansi;

import io.sqm.core.IdentifierHintArg;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;

/**
 * Renders an identifier-valued hint argument.
 */
public class IdentifierHintArgRenderer implements Renderer<IdentifierHintArg> {
    /**
     * Creates a renderer for an identifier-valued hint argument.
     */
    public IdentifierHintArgRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(IdentifierHintArg arg, RenderContext context, SqlWriter writer) {
        var identifier = arg.value();
        // Unquoted hint arguments can carry raw tokens such as sort_buffer_size=16M in MySQL's SET_VAR hint.
        // renderIdentifier applies quoteIfNeeded to unquoted values, which would turn that assignment into a quoted name.
        writer.append(identifier.quoted() ? renderIdentifier(identifier, context.dialect().quoter()) : identifier.value());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<IdentifierHintArg> targetType() {
        return IdentifierHintArg.class;
    }
}
