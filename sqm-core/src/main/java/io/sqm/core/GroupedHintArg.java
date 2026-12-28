package io.sqm.core;

import io.sqm.core.walk.NodeVisitor;

import java.util.List;

/**
 * An ordered group of hint arguments, such as a pair of relations in a join-order hint.
 */
public non-sealed interface GroupedHintArg extends HintArg {

    /**
     * Creates a group from ordered hint arguments.
     *
     * @param args nonempty argument list
     * @return the grouped hint argument
     */
    static GroupedHintArg of(List<HintArg> args) {
        return new Impl(args);
    }

    /**
     * Returns the members of this group.
     *
     * @return ordered arguments
     */
    List<HintArg> args();

    /**
     * {@inheritDoc}
     */
    @Override
    default <R> R accept(NodeVisitor<R> visitor) {
        return visitor.visitGroupedHintArg(this);
    }

    /**
     * Immutable representation of a grouped hint argument.
     *
     * @param args ordered arguments
     */
    record Impl(List<HintArg> args) implements GroupedHintArg {
        /**
         * Creates an immutable group.
         *
         * @param args nonempty argument list
         */
        public Impl {
            args = List.copyOf(args);
            if (args.isEmpty()) {
                throw new IllegalArgumentException("A hint argument group cannot be empty");
            }
        }
    }
}
