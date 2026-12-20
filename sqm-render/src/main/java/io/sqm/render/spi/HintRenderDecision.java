package io.sqm.render.spi;

import java.util.Objects;

/**
 * Describes how a registered renderer handles an attached statement or table hint.
 */
public sealed interface HintRenderDecision permits HintRenderDecision.Action, HintRenderDecision.Comment {
    /**
     * Rendering decisions that require no additional text.
     */
    enum Action implements HintRenderDecision {
        /**
         * Passes the hint to the dialect's native renderer.
         */
        NATIVE,
        /**
         * Leaves the hint out of the rendered SQL.
         */
        OMIT
    }

    /**
     * Replaces the hint with an ordinary SQL block comment.
     *
     * @param text comment contents without block-comment delimiters
     */
    record Comment(String text) implements HintRenderDecision {
        /**
         * Creates a comment replacement.
         *
         * @param text comment contents without block-comment delimiters
         * @throws IllegalArgumentException if the text contains a block-comment delimiter or a null character
         */
        public Comment {
            Objects.requireNonNull(text, "comment text");
            if (text.contains("/*") || text.contains("*/") || text.indexOf('\0') >= 0) {
                throw new IllegalArgumentException("Hint replacement comment contains a block-comment delimiter or a null character");
            }
        }
    }
}
