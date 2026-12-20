package io.sqm.render.spi;

import io.sqm.core.Node;
import io.sqm.render.SqlWriter;

import java.util.List;

/**
 * Renders a list of nodes as one SQL group, including its delimiters and separators.
 *
 * @param <T> the type of node in the list
 */
public interface ListRenderer<T extends Node> {
    /**
     * Returns the element type used to register this renderer.
     *
     * @return the element type
     */
    Class<T> elementType();

    /**
     * Renders the supplied nodes as a group.
     *
     * @param nodes the nodes in rendering order
     * @param context the render context
     * @param writer the SQL writer
     */
    void render(List<T> nodes, RenderContext context, SqlWriter writer);
}
