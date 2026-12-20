package io.sqm.render.spi;

import io.sqm.core.Hint;
import io.sqm.core.Node;
import io.sqm.render.defaults.DefaultRenderContext;
import io.sqm.render.defaults.DefaultSqlWriter;
import io.sqm.render.SqlText;
import io.sqm.render.SqlWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Rendering context coordinating dialect and writer interactions.
 */
public interface RenderContext {

    /**
     * Creates a render context for the provided dialect.
     *
     * @param dialect SQL dialect used for rendering.
     * @return a render context.
     */
    static RenderContext of(SqlDialect dialect) {
        return new DefaultRenderContext(dialect);
    }

    /**
     * Renders a list with the dialect's registered renderer for the given element type.
     *
     * @param <T> element type
     * @param elementType the type used to register the list renderer
     * @param nodes the nodes in rendering order
     * @param writer the writer for the surrounding SQL
     */
    default <T extends Node> void renderList(Class<T> elementType, List<T> nodes, SqlWriter writer) {
        dialect().renderers().requireListRenderer(elementType).render(nodes, this, writer);
    }

    /**
     * Applies the registered hint renderers' decisions, renders retained hints with the registered
     * list renderer or the supplied default, and writes replacement comments after that group.
     *
     * @param <H> hint type
     * @param hints the statement or table hint list
     * @param writer the writer for the surrounding SQL
     * @param defaultRenderer the renderer used when the repository has no list renderer for its element type
     */
    default <H extends Hint> void renderHints(List<H> hints, SqlWriter writer, ListRenderer<H> defaultRenderer) {
        renderHints(hints, writer, retained -> {
            var renderer = dialect().renderers().getListRenderer(defaultRenderer.elementType());
            if (renderer == null) {
                renderer = defaultRenderer;
            }
            renderer.render(retained, this, writer);
        });
    }

    /**
     * Applies the registered hint renderers' decisions before emitting wrappers or separators. The native
     * renderer receives only retained hints, in their original order, and is called only
     * for a nonempty list. Ordinary comments follow the retained native hints in the same
     * hint-list location.
     *
     * @param <H> the hint type
     * @param hints the statement or table hint list
     * @param writer the writer for the surrounding SQL
     * @param renderNative callback that renders and validates the retained native hints
     */
    default <H extends Hint> void renderHints(List<H> hints, SqlWriter writer, Consumer<List<H>> renderNative) {
        if (hints.isEmpty()) {
            return;
        }
        var renderers = dialect().renderers();
        var nativeHints = new ArrayList<H>();
        var comments = new ArrayList<String>();
        for (var hint : hints) {
            var renderer = renderers.getFor(hint);
            var decision = renderer instanceof HintRenderer<H> hook
                ? Objects.requireNonNull(hook.decision(hint, this), "hint render decision")
                : HintRenderDecision.Action.NATIVE;
            switch (decision) {
                case HintRenderDecision.Action.NATIVE -> nativeHints.add(hint);
                case HintRenderDecision.Action.OMIT -> { }
                case HintRenderDecision.Comment comment -> comments.add(comment.text());
            }
        }
        if (!nativeHints.isEmpty()) {
            renderNative.accept(List.copyOf(nativeHints));
        }
        for (var comment : comments) {
            writer.space().append("/* ").append(comment).append(" */");
        }
    }

    /**
     * Renders a node through its registered renderer, using the supplied default when absent.
     *
     * @param <T> node type
     * @param node the node to render
     * @param writer the SQL writer
     * @param defaultRenderer the renderer used when the repository has no registration for the node
     */
    default <T extends Node> void render(T node, SqlWriter writer, Renderer<T> defaultRenderer) {
        var renderer = dialect().renderers().getFor(node);
        if (renderer == null) {
            renderer = defaultRenderer;
        }
        renderer.render(node, this, writer);
    }

    /**
     * Gets the concrete implementation of a SQL dialect.
     *
     * @return a SQL dialect.
     */
    SqlDialect dialect();

    /**
     * Renders the node into an {@link SqlWriter}.
     *
        * @param <T>  node type.
     * @param node a node to render.
     * @param w    a writer.
     */
    default <T extends Node> void render(T node, SqlWriter w) {
        w.append(node);
    }

    /**
     * Renders the node into an {@link SqlWriter}.
     *
        * @param <T>  node type.
     * @param node a node to render.
        * @return rendered SQL text.
     */
    default <T extends Node> SqlText render(T node) {
        return render(node, RenderOptions.of(ParameterizationMode.Inline));
    }

    /**
     * Renders the node into an {@link SqlWriter}.
     *
        * @param <T>     node type.
     * @param node a node to render.
        * @param options render options.
        * @return rendered SQL text.
     */
    default <T extends Node> SqlText render(T node, RenderOptions options) {
        var preparedNode = dialect().beforeRender(node, options);
        var w = new DefaultSqlWriter(this);
        w.append(preparedNode.node());
        return w.toText(preparedNode.params());
    }
}
