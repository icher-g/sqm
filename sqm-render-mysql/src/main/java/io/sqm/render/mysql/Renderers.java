package io.sqm.render.mysql;

import io.sqm.render.spi.Renderer;
import io.sqm.render.spi.RenderersRepository;

import static io.sqm.render.ansi.Renderers.ansiCopy;

/**
 * Factory for MySQL renderers repository.
 */
public final class Renderers {

    private static RenderersRepository repository;

    private Renderers() {
    }

    /**
     * Returns a singleton MySQL renderers repository.
     *
     * @return MySQL renderers repository.
     */
    public static RenderersRepository mysql() {
        if (repository == null) {
            repository = registerDefaults(ansiCopy());
        }
        return repository;
    }

    /**
     * Creates an isolated MySQL renderer repository and applies the supplied overrides.
     *
     * @param renderers overrides applied after defaults, in registration order
     * @return the customized repository
     */
    public static RenderersRepository mysql(Renderer<?>... renderers) {
        var configured = registerDefaults(ansiCopy());
        for (var renderer : renderers) {
            configured.register(renderer);
        }
        return configured;
    }

    private static RenderersRepository registerDefaults(RenderersRepository renderersRepository) {
        return renderersRepository
            .register(new InsertStatementRenderer())
            .register(new UpdateStatementRenderer())
            .register(new DeleteStatementRenderer())
            .register(new LateralRenderer())
            .register(new LimitOffsetRenderer())
            .register(new GroupByRenderer())
            .register(new ConcatExprRenderer())
            .register(new RegexPredicateRenderer())
            .register(new TableRenderer())
            .register(new TableHintRenderer())
            .register(new IdentifierHintArgRenderer())
            .register(new SelectQueryRenderer())
            .registerListRenderer(new StatementHintListRenderer());
    }
}
