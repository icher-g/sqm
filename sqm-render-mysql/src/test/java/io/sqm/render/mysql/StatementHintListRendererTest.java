package io.sqm.render.mysql;

import io.sqm.core.StatementHint;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.StatementHintRenderer;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.defaults.DefaultSqlWriter;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.spi.HintRenderDecision;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.ListRenderer;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.RenderersRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.sqm.dsl.Dsl.*;
import static io.sqm.render.ansi.Renderers.ansiCopy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatementHintListRendererTest {
    @Test
    void registersMySqlStatementHintListsAndRendersOneBlock() {
        var ctx = RenderContext.of(new MySqlDialect());
        var writer = new DefaultSqlWriter(ctx);
        var hints = List.of(statementHint("MAX_EXECUTION_TIME", 1000), statementHint("BKA", "orders"));

        assertInstanceOf(StatementHintListRenderer.class, ctx.dialect().renderers().requireListRenderer(StatementHint.class));
        ctx.renderList(StatementHint.class, hints, writer);
        assertEquals("/*+ MAX_EXECUTION_TIME(1000) BKA(orders) */", writer.toText(List.of()).sql());
    }

    @Test
    void rendersNoBlockForAnEmptyList() {
        var ctx = RenderContext.of(new MySqlDialect());
        var writer = new DefaultSqlWriter(ctx);

        ctx.renderList(StatementHint.class, List.of(), writer);

        assertEquals("", writer.toText(List.of()).sql());
    }

    @Test
    void rejectsDialectsWithoutOptimizerHintSupport() {
        var ctx = RenderContext.of(new AnsiDialect());
        var writer = new DefaultSqlWriter(ctx);
        var hints = List.of(statementHint("MAX_EXECUTION_TIME", 1000));

        assertThrows(UnsupportedDialectFeatureException.class, () -> new StatementHintListRenderer().render(hints, ctx, writer));
    }

    @Test
    void requiresListRendererForRetainedHints() {
        var repo = ansiCopy().register(new SelectQueryRenderer());
        var dialect = new MySqlDialect() {
            /** {@inheritDoc} */
            @Override
            public RenderersRepository renderers() {
                return repo;
            }
        };
        var query = select(col("id")).hint("MAX_EXECUTION_TIME", 1000).from(tbl("orders")).build();

        var error = assertThrows(IllegalArgumentException.class, () -> RenderContext.of(dialect).render(query));
        assertEquals("No list renderer registered for element type=" + StatementHint.class.getName(), error.getMessage());
    }

    @Test
    void selectUsesRegisteredListRendererForRetainedHintsOnly() {
        var timeout = statementHint("MAX_EXECUTION_TIME", 1000);
        var blockName = statementHint("QB_NAME", "orders_query");
        var commented = statementHint("BKA", "orders");
        var omitted = statementHint("NO_ICP", "orders");
        var captured = new ArrayList<List<StatementHint>>();
        var nativeRenderer = new StatementHintListRenderer();
        var customRenderer = new ListRenderer<StatementHint>() {
            /** {@inheritDoc} */
            @Override
            public Class<StatementHint> elementType() {
                return StatementHint.class;
            }

            /** {@inheritDoc} */
            @Override
            public void render(List<StatementHint> hints, RenderContext ctx, SqlWriter writer) {
                captured.add(List.copyOf(hints));
                nativeRenderer.render(hints, ctx, writer);
            }
        };
        var hintRenderer = HintRenderer.withDecision(new StatementHintRenderer(), hint -> {
            if (hint == commented) {
                return new HintRenderDecision.Comment("BKA removed");
            }
            return hint == omitted ? HintRenderDecision.Action.OMIT : HintRenderDecision.Action.NATIVE;
        });
        var dialect = new MySqlDialect(hintRenderer);
        dialect.renderers().registerListRenderer(customRenderer);
        var ctx = RenderContext.of(dialect);
        var query = select(col("id")).hint(commented).hint(timeout).hint(omitted).hint(blockName)
            .from(tbl("orders")).build();
        var replacementOnly = select(col("id")).hint(commented).hint(omitted).from(tbl("orders")).build();

        assertEquals("SELECT /*+ MAX_EXECUTION_TIME(1000) QB_NAME(orders_query) */ /* BKA removed */ id FROM orders",
            normalize(ctx.render(query).sql()));
        assertEquals("SELECT /* BKA removed */ id FROM orders", normalize(ctx.render(replacementOnly).sql()));
        assertEquals(List.of(List.of(timeout, blockName)), captured);
    }

    private static String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
