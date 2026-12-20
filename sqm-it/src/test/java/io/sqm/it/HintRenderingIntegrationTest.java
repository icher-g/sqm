package io.sqm.it;

import io.sqm.core.Hint;
import io.sqm.core.SelectQuery;
import io.sqm.core.StatementHint;
import io.sqm.core.TableHint;
import io.sqm.parser.mysql.spi.MySqlSpecs;
import io.sqm.parser.spi.ParseContext;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.StatementHintRenderer;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.mysql.TableHintRenderer;
import io.sqm.render.oracle.spi.OracleDialect;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.HintRenderDecision;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.ParameterizationMode;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.RenderOptions;
import io.sqm.render.sqlserver.spi.SqlServerDialect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static io.sqm.dsl.Dsl.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HintRenderingIntegrationTest {
    @Test
    void rendersMySqlReplacementsOutsideNativeHintGroups() {
        var parser = ParseContext.of(new MySqlSpecs());
        var parsed = parser.parse(SelectQuery.class,
            "SELECT /*+ BKA(orders) MAX_EXECUTION_TIME(1000) NO_RANGE_OPTIMIZATION(orders) */ id "
                + "FROM orders IGNORE INDEX (idx_old) USE INDEX (idx_orders) FORCE INDEX FOR JOIN (idx_join)");
        assertTrue(parsed.ok(), parsed.errorMessage());

        var seen = new ArrayList<String>();
        var renderer = mysql(hint -> {
            var name = hint.name().value();
            seen.add(name);
            return switch (name) {
                case "BKA" -> new HintRenderDecision.Comment("BKA removed");
                case "IGNORE_INDEX" -> new HintRenderDecision.Comment("index hint removed");
                case "NO_RANGE_OPTIMIZATION", "FORCE_INDEX_FOR_JOIN" -> HintRenderDecision.Action.OMIT;
                default -> HintRenderDecision.Action.NATIVE;
            };
        });

        var sql = renderer.render(parsed.value()).sql();
        assertEquals("SELECT /*+ MAX_EXECUTION_TIME(1000) */ /* BKA removed */ id "
            + "FROM orders USE INDEX (idx_orders) /* index hint removed */", normalize(sql));
        assertEquals(List.of("BKA", "MAX_EXECUTION_TIME", "NO_RANGE_OPTIMIZATION",
            "IGNORE_INDEX", "USE_INDEX", "FORCE_INDEX_FOR_JOIN"), seen);
        var reparsed = parser.parse(SelectQuery.class, sql);
        assertTrue(reparsed.ok(), reparsed.errorMessage());
        assertEquals("MAX_EXECUTION_TIME", reparsed.value().hints().getFirst().name().value());
    }

    @Test
    void emitsNoNativeWrappersWhenAllMySqlHintsAreOverridden() {
        var query = select(col("id")).hint("MAX_EXECUTION_TIME", 1000)
            .from(tbl("orders").useIndex("idx_orders")).build();
        var omitted = mysql(hint -> HintRenderDecision.Action.OMIT);
        var commented = mysql(hint -> new HintRenderDecision.Comment("hint removed"));

        assertEquals("SELECT id FROM orders", normalize(omitted.render(query).sql()));
        assertEquals("SELECT /* hint removed */ id FROM orders /* hint removed */", normalize(commented.render(query).sql()));
    }

    @Test
    void hintArgumentsDoNotContributeBindValues() {
        var query = select(col("id")).hint("MAX_EXECUTION_TIME", 1000).hint("BKA", param())
            .from(tbl("orders").useIndex("idx_orders"))
            .where(col("id").eq(7)).build();
        var renderer = mysql(hint -> switch (hint.name().value()) {
            case "BKA" -> HintRenderDecision.Action.OMIT;
            case "USE_INDEX" -> new HintRenderDecision.Comment("index hint removed");
            default -> HintRenderDecision.Action.NATIVE;
        });

        var rendered = renderer.render(query, RenderOptions.of(ParameterizationMode.Bind));

        assertEquals("SELECT /*+ MAX_EXECUTION_TIME(1000) */ id FROM orders /* index hint removed */ WHERE id = ?",
            normalize(rendered.sql()));
        assertEquals(List.of(7), rendered.params());
    }

    @Test
    void rendersSqlServerTableCommentsAfterTheRetainedGroup() {
        var query = select(col("id"))
            .from(tbl("orders").hint("NOLOCK").hint("UPDLOCK").hint("HOLDLOCK")).build();
        var nativeRenderer = new io.sqm.render.sqlserver.TableHintRenderer();
        var commentNoLock = HintRenderer.withDecision(nativeRenderer, hint -> hint.name().value().equals("NOLOCK")
            ? new HintRenderDecision.Comment("lock hint removed")
            : HintRenderDecision.Action.NATIVE);
        var renderer = RenderContext.of(new SqlServerDialect(commentNoLock));

        assertEquals("SELECT id FROM orders WITH (UPDLOCK, HOLDLOCK) /* lock hint removed */",
            normalize(renderer.render(query).sql()));
        var omitAll = HintRenderer.withDecision(nativeRenderer, hint -> HintRenderDecision.Action.OMIT);
        var omit = RenderContext.of(new SqlServerDialect(omitAll));
        assertEquals("SELECT id FROM orders", normalize(omit.render(query).sql()));
    }

    @Test
    void rendersOracleStatementCommentsAfterTheNativeHintComment() {
        var query = select(col("id")).hint("FULL", id("orders")).hint("PARALLEL", 2)
            .hint("FIRST_ROWS", 10).from(tbl("orders")).build();
        var hintRenderer = HintRenderer.withDecision(new StatementHintRenderer(), hint -> switch (hint.name().value()) {
            case "FULL" -> new HintRenderDecision.Comment("scan hint removed");
            case "FIRST_ROWS" -> HintRenderDecision.Action.OMIT;
            default -> HintRenderDecision.Action.NATIVE;
        });
        var renderer = RenderContext.of(new OracleDialect(hintRenderer));

        assertEquals("SELECT /*+ PARALLEL(2) */ /* scan hint removed */ id FROM orders",
            normalize(renderer.render(query).sql()));
    }

    @Test
    void rendersMergeHintReplacementsInPostgresAndSqlServer() {
        var statement = merge("orders").source(tbl("source_orders")).hint("MERGE_HINT")
            .on(col("orders", "id").eq(col("source_orders", "id"))).whenMatchedDelete().build();
        var replacement = new HintRenderDecision.Comment("merge hint removed");
        var hintRenderer = HintRenderer.withDecision(new StatementHintRenderer(), hint -> replacement);
        for (var renderer : List.of(RenderContext.of(new PostgresDialect(hintRenderer)),
            RenderContext.of(new SqlServerDialect(hintRenderer)))) {
            assertEquals("MERGE /* merge hint removed */ INTO orders USING source_orders ON orders.id = source_orders.id WHEN MATCHED THEN DELETE",
                normalize(renderer.render(statement).sql()));
        }
    }

    @Test
    void rendersCommentReplacementsForUnsupportedAnsiHints() {
        var replacement = new HintRenderDecision.Comment("hint removed");
        var renderer = RenderContext.of(new AnsiDialect(
            HintRenderer.withDecision(new StatementHintRenderer(), hint -> replacement),
            HintRenderer.withDecision(new io.sqm.render.ansi.TableHintRenderer(), hint -> replacement)));

        assertEquals("SELECT /* hint removed */ id FROM orders /* hint removed */", normalize(renderer.render(
            select(col("id")).hint("STATEMENT_HINT").from(tbl("orders").hint("TABLE_HINT")).build()).sql()));
        assertEquals("INSERT /* hint removed */ INTO orders VALUES (1)", normalize(renderer.render(
            insert("orders").hint("STATEMENT_HINT").values(row(1)).build()).sql()));
        assertEquals("UPDATE /* hint removed */ orders SET id = 1", normalize(renderer.render(
            update("orders").hint("STATEMENT_HINT").set("id", lit(1)).build()).sql()));
        assertEquals("DELETE /* hint removed */ FROM orders", normalize(renderer.render(
            delete("orders").hint("STATEMENT_HINT").build()).sql()));
    }

    @Test
    void rendersIndividualMySqlHintsThroughTheirRegisteredRenderers() {
        var dialect = new MySqlDialect(new StatementHintRenderer() {
            /** {@inheritDoc} */
            @Override
            public void render(StatementHint hint, RenderContext ctx, SqlWriter writer) {
                writer.append("MAX_EXECUTION_TIME(250)");
            }
        }, new TableHintRenderer() {
            /** {@inheritDoc} */
            @Override
            public void render(TableHint hint, RenderContext ctx, SqlWriter writer) {
                writer.append("FORCE INDEX (idx_orders)");
            }
        });
        var query = select(col("id")).hint("MAX_EXECUTION_TIME", 1000).from(tbl("orders").useIndex("idx_orders")).build();

        assertEquals("SELECT /*+ MAX_EXECUTION_TIME(250) */ id FROM orders FORCE INDEX (idx_orders)",
            normalize(RenderContext.of(dialect).render(query).sql()));
        assertEquals("SELECT /*+ MAX_EXECUTION_TIME(1000) */ id FROM orders USE INDEX (idx_orders)",
            normalize(RenderContext.of(new MySqlDialect()).render(query).sql()));
    }

    private static RenderContext mysql(Function<Hint, HintRenderDecision> decision) {
        return RenderContext.of(new MySqlDialect(
            HintRenderer.withDecision(new StatementHintRenderer(), decision),
            HintRenderer.withDecision(new TableHintRenderer(), decision)));
    }

    private static String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
