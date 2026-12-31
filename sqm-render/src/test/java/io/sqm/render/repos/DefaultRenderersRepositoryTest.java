package io.sqm.render.repos;

import io.sqm.core.ColumnExpr;
import io.sqm.core.Expression;
import io.sqm.core.Node;
import io.sqm.dsl.Dsl;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.ListRenderer;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;
import io.sqm.render.spi.RenderersRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRenderersRepositoryTest {

    @Test
    void registerAndRetrieveRenderers() {
        RenderersRepository repo = new DefaultRenderersRepository();
        var renderer = new ColumnRenderer();

        repo.register(renderer);

        assertSame(renderer, repo.get(ColumnExpr.class));
        assertSame(renderer, repo.getFor(Dsl.col("a")));
        assertSame(renderer, repo.require(ColumnExpr.class));
        assertSame(renderer, repo.requireFor(Dsl.col("b")));

        var replacement = new ColumnRenderer();
        repo.register(replacement);
        assertSame(replacement, repo.requireFor(Dsl.col("c")));
    }

    @Test
    void requireThrowsWhenMissing() {
        RenderersRepository repo = new DefaultRenderersRepository();

        var ex = assertThrows(IllegalArgumentException.class, () -> repo.require(Expression.class));
        assertTrue(ex.getMessage().contains("No handler registered"));
    }

    @Test
    void registersListRenderersSeparatelyFromIndividualRenderers() {
        var renderer = new ColumnRenderer();
        var initialListRenderer = new ColumnListRenderer();
        var replacement = new ColumnListRenderer();
        var repo = new DefaultRenderersRepository().register(renderer).registerListRenderer(initialListRenderer);

        assertSame(initialListRenderer, repo.requireListRenderer(ColumnExpr.class));
        repo.registerListRenderer(replacement);
        assertSame(replacement, repo.requireListRenderer(ColumnExpr.class));
        assertSame(renderer, repo.require(ColumnExpr.class));
        assertNull(repo.getListRenderer(Expression.class));
        assertThrows(IllegalArgumentException.class, () -> repo.requireListRenderer(Expression.class));
    }

    @Test
    void supportsRepositoriesThatImplementOnlyIndividualRenderers() {
        var delegate = new DefaultRenderersRepository();
        var repo = new RenderersRepository() {
            /** {@inheritDoc} */
            @Override
            public <T extends Node> Renderer<T> get(Class<T> type) {
                return delegate.get(type);
            }

            /** {@inheritDoc} */
            @Override
            public RenderersRepository register(Renderer<?> renderer) {
                delegate.register(renderer);
                return this;
            }
        };
        var renderer = new ColumnRenderer();
        repo.register(renderer);

        assertSame(renderer, repo.require(ColumnExpr.class));
        assertNull(repo.getListRenderer(ColumnExpr.class));
        assertThrows(UnsupportedOperationException.class, () -> repo.registerListRenderer(new ColumnListRenderer()));
    }

    private static final class ColumnListRenderer implements ListRenderer<ColumnExpr> {
        /** {@inheritDoc} */
        @Override
        public Class<ColumnExpr> elementType() {
            return ColumnExpr.class;
        }

        /** {@inheritDoc} */
        @Override
        public void render(List<ColumnExpr> nodes, RenderContext ctx, SqlWriter writer) {
            writer.comma(nodes);
        }
    }

    private static final class ColumnRenderer implements Renderer<ColumnExpr> {
        @Override
        public void render(ColumnExpr node, RenderContext ctx, SqlWriter w) {
            w.append(node.name().value());
        }

        @Override
        public Class<ColumnExpr> targetType() {
            return ColumnExpr.class;
        }
    }
}

