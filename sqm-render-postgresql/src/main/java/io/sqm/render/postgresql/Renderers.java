package io.sqm.render.postgresql;

import io.sqm.render.spi.Renderer;
import io.sqm.render.spi.RenderersRepository;

import static io.sqm.render.ansi.Renderers.ansiCopy;

/**
 * Factory for PostgreSQL renderers repository.
 */
public final class Renderers {

    private static RenderersRepository repository;

    private Renderers() {
    }

    /**
     * Returns a singleton PostgreSQL renderers repository.
     *
     * @return PostgreSQL renderers repository.
     */
    public static RenderersRepository postgres() {
        if (repository == null) {
            repository = registerDefaults(ansiCopy());
        }
        return repository;
    }

    /**
     * Creates an isolated PostgreSQL renderers repository and applies custom renderers after the defaults.
     * When several renderers target the same node type, the last one takes precedence.
     *
     * @param renderers custom renderers in registration order
     * @return a PostgreSQL renderers repository with the supplied overrides
     */
    public static RenderersRepository postgres(Renderer<?>... renderers) {
        var repository = registerDefaults(ansiCopy());
        for (var renderer : renderers) {
            repository.register(renderer);
        }
        return repository;
    }

    private static RenderersRepository registerDefaults(RenderersRepository r) {
        return r
            .register(new SelectQueryRenderer())
            .register(new StatementHintRenderer())
            .register(new GroupedHintArgRenderer())
            .register(new IdentifierHintArgRenderer())
            .register(new ExpressionHintArgRenderer())
            .register(new QualifiedNameHintArgRenderer())
            .registerListRenderer(new StatementHintListRenderer())
            .register(new CteDefRenderer())
            .register(new InsertStatementRenderer())
            .register(new UpdateStatementRenderer())
            .register(new DeleteStatementRenderer())
            .register(new MergeStatementRenderer())
            .register(new MergeClauseRenderer())
            .register(new MergeUpdateActionRenderer())
            .register(new MergeDeleteActionRenderer())
            .register(new MergeDoNothingActionRenderer())
            .register(new MergeInsertActionRenderer())
            .register(new AnyAllPredicateRenderer())
            .register(new FunctionExprRenderer())
            .register(new SequenceValueExprRenderer())
            .register(new SampledTableRenderer())
            .register(new CastExprRenderer());
    }
}
