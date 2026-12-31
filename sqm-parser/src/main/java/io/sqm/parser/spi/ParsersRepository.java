package io.sqm.parser.spi;

import io.sqm.core.Expression;
import io.sqm.core.Node;
import io.sqm.core.repos.HandlersRepository;
import io.sqm.parser.AtomicExprParser;
import io.sqm.parser.core.TokenType;

import java.util.List;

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

    /**
     * Supplies the possible leading tokens for a registered shared atomic parser.
     * Hints must cover every token the parser can match. Omit the hints to allow
     * every token. Replacing a parser clears its hints. Repositories without
     * atomic filtering support may ignore them.
     *
     * @param type          target type in {@link AtomicExprParser#defaultAtomicTypes(boolean)}
     * @param leadingTokens possible first token types
     * @return this repository
     */
    default ParsersRepository registerAtomicHints(Class<? extends Expression> type, TokenType... leadingTokens) {
        throw new UnsupportedOperationException("Atomic hints registration is not supported by this repository");
    }

    /**
     * Adds an already registered parser target to postfix dispatch. New target
     * types are tried in registration order. Updating a target's hints keeps its
     * position. The handler must implement {@link MatchableParser} and
     * {@link InfixParser} and accept an expression as its left operand. The token
     * types must include every possible match. Omit them to allow every token.
     * Replacing a handler through {@link #register(Parser)} clears its hints.
     *
     * @param type          target type of the registered parser
     * @param leadingTokens possible first token types of the postfix syntax
     * @return this repository
     * @throws IllegalArgumentException      if the type has no compatible registered handler
     * @throws UnsupportedOperationException if the repository has no postfix dispatch support
     */
    default ParsersRepository registerPostfixHints(Class<? extends Expression> type, TokenType... leadingTokens) {
        throw new UnsupportedOperationException("Postfix hints registration is not supported by this repository");
    }

    /**
     * Returns the shared atomic candidates for the next token and scope in
     * grammar precedence order. The default returns all candidates valid in
     * that scope.
     *
     * @param token        the next token type
     * @param patternScope whether pattern-specific expressions are available
     * @return eligible shared atomic parser target types
     */
    default List<Class<? extends Expression>> atomicTypes(TokenType token, boolean patternScope) {
        return AtomicExprParser.defaultAtomicTypes(patternScope);
    }

    /**
     * Returns the registered postfix targets eligible for the next token, in
     * dispatch order. The default returns an empty list. A repository can
     * return the same ordered candidates for every token to allow all probes.
     *
     * @param token the next token type
     * @return eligible postfix parser target types
     */
    default List<Class<? extends Expression>> postfixTypes(TokenType token) {
        return List.of();
    }
}
