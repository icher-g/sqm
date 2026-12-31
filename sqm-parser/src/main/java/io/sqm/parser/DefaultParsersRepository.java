package io.sqm.parser;

import io.sqm.core.Expression;
import io.sqm.core.Node;
import io.sqm.core.repos.Handler;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple, thread-safe registry of SpecParsers by (model type).
 */
public class DefaultParsersRepository implements ParsersRepository {

    private final Map<Class<?>, Handler<?>> parsers = new ConcurrentHashMap<>();
    private final Map<Class<?>, ListParser<?>> listParsers = new ConcurrentHashMap<>();
    private final Set<Class<? extends Expression>> postfixOrder = new LinkedHashSet<>();
    private final Map<Class<?>, Set<TokenType>> atomicTokens = new HashMap<>();
    private final Map<Class<?>, Set<TokenType>> postfixTokens = new HashMap<>();
    private volatile AtomicDispatch atomicDispatch;
    private volatile TokenDispatch postfixDispatch;

    /**
     * Creates an empty parser repository.
     */
    public DefaultParsersRepository() {
    }

    private static TokenDispatch buildTokenDispatch(Collection<Class<? extends Expression>> order, Map<Class<?>, Set<TokenType>> hints) {
        var tokens = EnumSet.noneOf(TokenType.class);
        hints.values().forEach(tokens::addAll);
        var byToken = new EnumMap<TokenType, List<Class<? extends Expression>>>(TokenType.class);
        for (var token : tokens) {
            byToken.put(token, order.stream()
                .filter(type -> {
                    var starts = hints.get(type);
                    return starts == null || starts.contains(token);
                })
                .toList());
        }
        var unhinted = order.stream()
            .filter(type -> !hints.containsKey(type))
            .toList();
        return new TokenDispatch(byToken, unhinted);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Node> Parser<T> get(Class<T> type) {
        var p = parsers.get(type);
        if (p != null) {
            return (Parser<T>) p;
        }
        return null;
    }

    @Override
    public synchronized <T extends Node> ParsersRepository register(Class<T> type, Parser<?> handler) {
        if (atomicTokens.remove(type) != null) {
            atomicDispatch = null;
        }
        if (postfixTokens.remove(type) != null) {
            postfixDispatch = null;
        }
        parsers.put(type, handler);
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T extends Node> ListParser<T> getListParser(Class<T> elementType) {
        return (ListParser<T>) listParsers.get(elementType);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParsersRepository registerListParser(ListParser<?> parser) {
        listParsers.put(parser.elementType(), parser);
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized ParsersRepository registerAtomicHints(Class<? extends Expression> type, TokenType... leadingTokens) {
        var starts = Set.of(leadingTokens);
        if (starts.isEmpty()) {
            atomicTokens.remove(type);
        }
        else {
            atomicTokens.put(type, starts);
        }
        atomicDispatch = null;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized ParsersRepository registerPostfixHints(Class<? extends Expression> type, TokenType... leadingTokens) {
        var parser = require(type);
        if (!(parser instanceof MatchableParser<?> && parser instanceof InfixParser<?, ?>)) {
            throw new IllegalArgumentException("A postfix parser must implement MatchableParser and InfixParser");
        }
        var starts = Set.of(leadingTokens);
        postfixOrder.add(type);
        if (starts.isEmpty()) {
            postfixTokens.remove(type);
        }
        else {
            postfixTokens.put(type, starts);
        }
        postfixDispatch = null;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Class<? extends Expression>> atomicTypes(TokenType token, boolean patternScope) {
        var dispatch = atomicDispatch;
        if (dispatch == null) {
            synchronized (this) {
                if (atomicDispatch == null) {
                    atomicDispatch = new AtomicDispatch(
                        buildTokenDispatch(AtomicExprParser.defaultAtomicTypes(false), atomicTokens),
                        buildTokenDispatch(AtomicExprParser.defaultAtomicTypes(true), atomicTokens)
                    );
                }
                dispatch = atomicDispatch;
            }
        }
        var candidates = patternScope ? dispatch.pattern() : dispatch.ordinary();
        return candidates.byToken().getOrDefault(token, candidates.unhinted());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Class<? extends Expression>> postfixTypes(TokenType token) {
        var dispatch = postfixDispatch();
        return dispatch.byToken().getOrDefault(token, dispatch.unhinted());
    }

    private TokenDispatch postfixDispatch() {
        var dispatch = postfixDispatch;
        if (dispatch != null) {
            return dispatch;
        }
        synchronized (this) {
            if (postfixDispatch == null) {
                postfixDispatch = buildTokenDispatch(postfixOrder, postfixTokens);
            }
            return postfixDispatch;
        }
    }

    private record AtomicDispatch(TokenDispatch ordinary, TokenDispatch pattern) {
    }

    private record TokenDispatch(Map<TokenType, List<Class<? extends Expression>>> byToken, List<Class<? extends Expression>> unhinted) {
    }
}
