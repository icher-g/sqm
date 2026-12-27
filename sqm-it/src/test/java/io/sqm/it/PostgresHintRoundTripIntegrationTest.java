package io.sqm.it;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QuoteStyle;
import io.sqm.core.Statement;
import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlDialectId;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.parser.postgresql.spi.PostgresSpecs;
import io.sqm.parser.spi.ParseContext;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.IdentifierHintArgRenderer;
import io.sqm.render.postgresql.StatementHintRenderer;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.HintRenderDecision;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.ListRenderer;
import io.sqm.render.spi.ParameterizationMode;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.RenderOptions;
import io.sqm.render.spi.Renderer;
import io.sqm.transpile.SqlTranspiler;
import io.sqm.transpile.TranspileOptions;
import io.sqm.transpile.TranspileStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.param;
import static io.sqm.dsl.Dsl.select;
import static io.sqm.dsl.Dsl.tbl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresHintRoundTripIntegrationTest {
    private final ParseContext parser = ParseContext.of(new PostgresSpecs());
    private final RenderContext renderer = RenderContext.of(new PostgresDialect());

    @ParameterizedTest
    @ValueSource(strings = {
        "/*+ SeqScan(orders) */ SELECT id FROM orders",
        "SELECT /*+ SeqScan(orders) */ id FROM orders"
    })
    void roundTripsBothSelectPlacements(String input) {
        var parsed = parse(input);
        var rendered = renderer.render(parsed).sql();

        assertEquals("SELECT /*+ SeqScan(orders) */ id FROM orders", normalize(rendered));
        assertEquals(parsed, parse(rendered));
    }

    @Test
    void preservesJoinPairsQuotedNamesAndHintOrder() {
        var parsed = parse("SELECT /*+ Leading(((a b) c)) IndexScan(\"Order \"\"Items\"\"\" idx_a idx_b) "
            + "Rows(a b +10) */ id FROM orders");
        var rendered = renderer.render(parsed).sql();

        assertEquals("SELECT /*+ Leading(((a b) c)) IndexScan(\"Order \"\"Items\"\"\" idx_a idx_b) "
            + "Rows(a b +10) */ id FROM orders", normalize(rendered));
        assertEquals(parsed, parse(rendered));
    }

    @Test
    void selectUsesRegisteredListAndGroupedArgumentRenderers() {
        var identifierRenderer = new IdentifierHintArgRenderer() {
            @Override
            public void render(IdentifierHintArg node, RenderContext context, SqlWriter writer) {
                writer.append("custom_").append(node.value().value());
            }
        };
        var dialect = new PostgresDialect(identifierRenderer, new Renderer<GroupedHintArg>() {
            @Override
            public Class<GroupedHintArg> targetType() {
                return GroupedHintArg.class;
            }

            @Override
            public void render(GroupedHintArg node, RenderContext context, SqlWriter writer) {
                writer.append("(orders customers)");
            }
        });
        var base = dialect.renderers().requireListRenderer(StatementHint.class);
        dialect.renderers().registerListRenderer(new ListRenderer<StatementHint>() {
            @Override
            public Class<StatementHint> elementType() {
                return StatementHint.class;
            }

            @Override
            public void render(List<StatementHint> hints, RenderContext context, SqlWriter writer) {
                base.render(hints, context, writer);
                writer.space().append("/* custom list */");
            }
        });
        var statement = parse("SELECT /*+ Leading((a b)) SeqScan(orders) */ id FROM orders");

        assertEquals("SELECT /*+ Leading((orders customers)) SeqScan(custom_orders) */ /* custom list */ id FROM orders",
            normalize(RenderContext.of(dialect).render(statement).sql()));
    }

    @Test
    void roundTripsUnrecognizedHintsAndDefersArgumentRulesToValidation() {
        var sql = "SELECT /*+ FutureHint((orders idx_a idx_b)) SeqScan() Leading((a b c)) Parallel(orders ?) */ id FROM orders";
        var parsed = parse(sql);
        var rendered = renderer.render(parsed);

        assertEquals(sql, normalize(rendered.sql()));
        assertEquals(parsed, parse(rendered.sql()));
        assertTrue(rendered.params().isEmpty());
    }

    @Test
    void keepsReplacementCommentsOutsideTheHintBlockAndBindsOnlySqlLiterals() {
        var query = select(col("id")).from(tbl("orders"))
            .hint("SeqScan", "orders").hint("Parallel", "orders", 2, "hard")
            .where(col("id").eq(7)).build();
        var hintRenderer = HintRenderer.withDecision(new StatementHintRenderer(), hint ->
            "SeqScan".equals(hint.name().value())
                ? new HintRenderDecision.Comment("scan hint removed") : HintRenderDecision.Action.NATIVE);
        var context = RenderContext.of(new PostgresDialect(hintRenderer));

        var rendered = context.render(query, RenderOptions.of(ParameterizationMode.Bind));

        assertEquals("SELECT /*+ Parallel(orders 2 hard) */ /* scan hint removed */ id FROM orders WHERE id = ?",
            normalize(rendered.sql()));
        assertEquals(List.of(7), rendered.params());
    }

    @Test
    void rejectsBindMarkersInsideNativeHints() {
        var query = select(col("id")).from(tbl("orders")).hint("Parallel", "orders", param()).build();

        assertThrows(UnsupportedDialectFeatureException.class, () -> renderer.render(query));
    }

    @Test
    void rejectsCommentDelimitersInUnrecognizedHints() {
        var query = select(col("id")).from(tbl("orders"))
            .hint("FutureHint", id("orders*/", QuoteStyle.DOUBLE_QUOTE))
            .build();

        assertThrows(UnsupportedDialectFeatureException.class, () -> renderer.render(query));
    }

    @Test
    void transpilingToAnotherDialectReportsThatTheHintWasDropped() {
        var transpiler = SqlTranspiler.builder()
            .sourceDialect(SqlDialectId.POSTGRESQL).targetDialect(SqlDialectId.MYSQL)
            .options(new TranspileOptions(true, false, true, true))
            .build();

        var result = transpiler.transpile("SELECT /*+ SeqScan(orders) */ id FROM orders");

        assertEquals(TranspileStatus.SUCCESS_WITH_WARNINGS, result.status(), result.problems().toString());
        assertEquals("SELECT id FROM orders", normalize(result.sql().orElseThrow()));
        assertEquals("POSTGRES_HINTS_DROPPED", result.warnings().getFirst().code());
    }

    private Statement parse(String sql) {
        var result = parser.parse(Statement.class, sql);
        assertTrue(result.ok(), result.errorMessage());
        return result.value();
    }

    private static String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
