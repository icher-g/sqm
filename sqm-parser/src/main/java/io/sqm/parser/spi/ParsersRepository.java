package io.sqm.parser.spi;

import io.sqm.core.Node;
import io.sqm.core.repos.HandlersRepository;

/**
 * A base interface for the spec parsers' repository.
 */
public interface ParsersRepository extends HandlersRepository<Parser<?>> {
    /**
     * Returns a SpecParser for the specific class.
     *
     * @param type the type of the class which parser is needed.
     * @param <T>  the actual type of the entity to be parsed.
     * @return a SpecParser for the required type.
     */
    @Override
    <T extends Node> Parser<T> get(Class<T> type);

    /**
     * Returns a SpecParser for the provided entity.
     *
     * @param instance an instance of the entity that needs to be parsed.
     * @param <T>      the actual type of the entity to be parsed.
     * @return a SpecParser.
     */
    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Parser<T> getFor(T instance) {
        return (Parser<T>) HandlersRepository.super.getFor(instance);
    }

    /**
     * Returns a SpecParser if found or throws an exception otherwise.
     *
     * @param type the type of the class which parser is needed.
     * @param <T>  the actual type of the entity to be parsed.
     * @return a SpecParser
     * @throws IllegalArgumentException if no parser found.
     */
    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Parser<T> require(Class<T> type) {
        return (Parser<T>) HandlersRepository.super.require(type);
    }

    /**
     * Returns a SpecParser if found or throws an exception otherwise.
     *
     * @param instance an instance of the entity that needs to be parsed.
     * @param <T>      the actual type of the entity to be parsed.
     * @return a SpecParser
     * @throws IllegalArgumentException if no spec parser found.
     */
    @Override
    @SuppressWarnings("unchecked")
    default <T extends Node> Parser<T> requireFor(T instance) {
        return (Parser<T>) HandlersRepository.super.requireFor(instance);
    }

    /**
     * Registers a new spec parser for a type.
     *
     * @param handler the spec parser implementation
     * @return this.
     */
    @Override
    default ParsersRepository register(Parser<?> handler) {
        return register(handler.targetType(), handler);
    }

    /**
     * Registers a new spec parser for a type.
     *
     * @param type    the type of the entity to be parsed.
     * @param handler the spec parser implementation
     * @param <T>     the type of the entity.
     * @return this.
     */
    <T extends Node> ParsersRepository register(Class<T> type, Parser<?> handler);

    /**
     * Looks up a list parser by its exact element type.
     *
     * @param <T>         element type
     * @param elementType registered element type
     * @return the list parser, or {@code null} when absent
     */
    default <T extends Node> ListParser<T> getListParser(Class<T> elementType) {
        return null;
    }

    /**
     * Looks up a required list parser by its exact element type.
     *
     * @param <T>         element type
     * @param elementType registered element type
     * @return the list parser
     * @throws IllegalArgumentException when no list parser is registered for the type
     */
    default <T extends Node> ListParser<T> requireListParser(Class<T> elementType) {
        var parser = getListParser(elementType);
        if (parser == null) {
            throw new IllegalArgumentException("No list parser registered for element type=" + elementType.getName());
        }
        return parser;
    }

    /**
     * Registers a list parser, replacing any previous registration for its element type.
     *
     * @param parser the list parser to register
     * @return this repository
     * @throws UnsupportedOperationException if the repository supports only individual parsers
     */
    default ParsersRepository registerListParser(ListParser<?> parser) {
        throw new UnsupportedOperationException("List parser registration is not supported by this repository");
    }
}
