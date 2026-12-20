package io.sqm.render.spi;

import io.sqm.core.Node;
import io.sqm.core.repos.HandlersRepository;

/**
 * Repository of renderers for individual nodes and node lists.
 */
public interface RenderersRepository extends HandlersRepository<Renderer<?>> {
    @Override
    <T extends Node> Renderer<T> get(Class<T> type);

    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Renderer<T> getFor(T instance) {
        return (Renderer<T>) HandlersRepository.super.getFor(instance);
    }

    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Renderer<T> require(Class<T> type) {
        return (Renderer<T>) HandlersRepository.super.require(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Renderer<T> requireFor(T instance) {
        return (Renderer<T>) HandlersRepository.super.requireFor(instance);
    }

    @Override
    RenderersRepository register(Renderer<?> handler);

    /**
     * Looks up a list renderer by its exact element type.
     *
     * @param <T> element type
     * @param elementType the registered type of the list elements
     * @return the list renderer, or {@code null} if none is registered
     */
    default <T extends Node> ListRenderer<T> getListRenderer(Class<T> elementType) {
        return null;
    }

    /**
     * Looks up a required list renderer by its exact element type.
     *
     * @param <T> element type
     * @param elementType the registered type of the list elements
     * @return the list renderer
     * @throws IllegalArgumentException if no list renderer is registered for this element type
     */
    default <T extends Node> ListRenderer<T> requireListRenderer(Class<T> elementType) {
        var renderer = getListRenderer(elementType);
        if (renderer == null) {
            throw new IllegalArgumentException("No list renderer registered for element type=" + elementType.getName());
        }
        return renderer;
    }

    /**
     * Registers a list renderer for its element type, replacing any previous list renderer for that type.
     *
     * @param renderer the list renderer to register
     * @return this repository
     * @throws UnsupportedOperationException if this repository supports only individual node renderers
     */
    default RenderersRepository registerListRenderer(ListRenderer<?> renderer) {
        throw new UnsupportedOperationException("List renderer registration is not supported by this repository");
    }
}
