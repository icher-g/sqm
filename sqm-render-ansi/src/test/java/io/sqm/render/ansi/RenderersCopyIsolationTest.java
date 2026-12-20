package io.sqm.render.ansi;

import io.sqm.core.LimitOffset;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.Renderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class RenderersCopyIsolationTest {

    @Test
    void ansiCopy_returns_isolated_repository() {
        var shared = Renderers.ansi();
        var copy = Renderers.ansiCopy();

        assertNotSame(shared, copy);
        assertInstanceOf(LimitOffsetRenderer.class, shared.require(LimitOffset.class));
        assertInstanceOf(LimitOffsetRenderer.class, copy.require(LimitOffset.class));

        copy.register(new Renderer<LimitOffset>() {
            @Override
            public Class<LimitOffset> targetType() {
                return LimitOffset.class;
            }

            @Override
            public void render(LimitOffset node, RenderContext ctx, SqlWriter w) {
                w.append("FORCED");
            }
        });

        assertInstanceOf(LimitOffsetRenderer.class, shared.require(LimitOffset.class));
    }

    @Test
    void allowsIsolatedRendererOverridesForAnsiDialects() {
        var first = new LimitOffsetRenderer();
        var last = new LimitOffsetRenderer();
        var repo = Renderers.ansi(first, last);

        assertSame(last, repo.require(LimitOffset.class));
        assertSame(last, new AnsiDialect(last).renderers().require(LimitOffset.class));
        var versioned = new AnsiDialect(SqlDialectVersion.of(1992), last);
        assertSame(last, versioned.renderers().require(LimitOffset.class));
        assertFalse(versioned.capabilities().supports(SqlFeature.IS_DISTINCT_FROM_PREDICATE));
        assertNotSame(last, Renderers.ansi().require(LimitOffset.class));
    }
}

