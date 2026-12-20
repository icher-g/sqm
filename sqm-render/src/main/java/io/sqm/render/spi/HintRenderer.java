package io.sqm.render.spi;

import io.sqm.core.Hint;
import io.sqm.render.SqlWriter;

import java.util.Objects;
import java.util.function.Function;

/**
 * Renders an individual hint and can choose how it appears in an attached hint list.
 *
 * @param <H> the hint type
 */
public interface HintRenderer<H extends Hint> extends Renderer<H> {
    /**
     * Adds a hint-list decision to an existing native renderer.
     *
     * @param <H>      the hint type
     * @param renderer the renderer used for retained hints
     * @param decide   the decision function used at hint lists
     * @return a renderer that can be registered for this hint type
     */
    static <H extends Hint> HintRenderer<H> withDecision(Renderer<H> renderer, Function<? super H, HintRenderDecision> decide) {
        Objects.requireNonNull(renderer, "hint renderer");
        Objects.requireNonNull(decide, "hint decision");
        return new HintRenderer<>() {
            /** {@inheritDoc} */
            @Override
            public HintRenderDecision decision(H hint, RenderContext ctx) {
                return decide.apply(hint);
            }

            /** {@inheritDoc} */
            @Override
            public void render(H hint, RenderContext ctx, SqlWriter writer) {
                renderer.render(hint, ctx, writer);
            }

            /** {@inheritDoc} */
            @Override
            public Class<? extends H> targetType() {
                return renderer.targetType();
            }
        };
    }

    /**
     * Chooses the output for a hint before the list renderer writes its delimiters.
     *
     * @param hint the attached hint
     * @param ctx  the render context
     * @return a non-null decision, native by default
     */
    default HintRenderDecision decision(H hint, RenderContext ctx) {
        return HintRenderDecision.Action.NATIVE;
    }
}
