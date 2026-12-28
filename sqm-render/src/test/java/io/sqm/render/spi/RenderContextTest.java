package io.sqm.render.spi;

import io.sqm.core.ColumnExpr;
import io.sqm.core.Expression;
import io.sqm.core.StatementHint;
import io.sqm.core.LiteralExpr;
import io.sqm.core.OrdinalParamExpr;
import io.sqm.core.SelectQuery;
import io.sqm.render.RenderTestDialect;
import io.sqm.render.SqlText;
import io.sqm.render.SqlWriter;
import io.sqm.render.defaults.DefaultSqlWriter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.sqm.dsl.Dsl.lit;
import static io.sqm.dsl.Dsl.param;
import static io.sqm.dsl.Dsl.select;
import static io.sqm.dsl.Dsl.statementHint;
import static org.junit.jupiter.api.Assertions.*;

class RenderContextTest {

    @Test
    void renderItemsUsesRegisteredRenderersAndSeparatesOnlyExistingItems() {
        var renderer = new LiteralRenderer();
        var context = RenderContext.of(new RenderTestDialect().register(renderer));
        var writer = new DefaultSqlWriter(context);

        renderer.renderItems(List.of(), " ", writer);
        renderer.renderItems(List.of(lit(1), lit(2)), " ", writer);

        assertEquals("1 2", writer.toText(List.of()).sql());
    }

    @Test
    void renderInlineUsesFormatterAndNoParams() {
        var dialect = new RenderTestDialect()
            .register(new LiteralRenderer())
            .register(new ColumnRenderer());
        var ctx = RenderContext.of(dialect);

        SqlText text = ctx.render(Expression.literal(7));

        assertEquals("7", text.sql());
        assertTrue(text.params().isEmpty());
    }

    @Test
    void renderBindParameterizesLiterals() {
        var dialect = new RenderTestDialect()
            .register(new OrdinalParamRenderer());
        var ctx = RenderContext.of(dialect);

        SqlText text = ctx.render(Expression.literal(9), RenderOptions.of(ParameterizationMode.Bind));

        assertEquals("$1", text.sql());
        assertEquals(1, text.params().size());
        assertEquals(9, text.params().getFirst());
    }

    @Test
    void beforeRenderThrowsWhenParamsAlreadyPresent() {
        var dialect = new RenderTestDialect();

        var ex = assertThrows(IllegalStateException.class, () ->
            dialect.beforeRender(OrdinalParamExpr.of(1), RenderOptions.of(ParameterizationMode.Bind)));

        assertTrue(ex.getMessage().contains("already has parameters"));
    }

    @Test
    void rejectsUnsafeBlockCommentContents() {
        assertThrows(IllegalArgumentException.class, () -> new HintRenderDecision.Comment("/* nested"));
        assertThrows(IllegalArgumentException.class, () -> new HintRenderDecision.Comment("early */ end"));
        assertThrows(IllegalArgumentException.class, () -> new HintRenderDecision.Comment("contains \0"));
    }

    @Test
    void splitsNativeHintsAndCommentsBeforeRendering() {
        var omitted = statementHint("OMITTED");
        var retained = statementHint("KEPT");
        var replaced = statementHint("REPLACED");
        var dialect = new RenderTestDialect().register(new HintRenderer<StatementHint>() {
            /** {@inheritDoc} */
            @Override
            public HintRenderDecision decision(StatementHint hint, RenderContext context) {
                return switch (hint.name().value()) {
                    case "OMITTED" -> HintRenderDecision.Action.OMIT;
                    case "REPLACED" -> new HintRenderDecision.Comment("replacement");
                    default -> HintRenderer.super.decision(hint, context);
                };
            }

            /** {@inheritDoc} */
            @Override
            public Class<StatementHint> targetType() {
                return StatementHint.class;
            }

            /** {@inheritDoc} */
            @Override
            public void render(StatementHint hint, RenderContext ctx, SqlWriter writer) {
                writer.append(hint.name().value());
            }
        });
        var ctx = RenderContext.of(dialect);
        var writer = new DefaultSqlWriter(ctx);
        writer.append("SELECT");

        ctx.renderHints(List.of(omitted, replaced, retained), writer, nativeHints -> {
            assertEquals(List.of(retained), nativeHints);
            writer.space().append("/*+ KEPT */");
        });
        ctx.renderHints(List.of(), writer, nativeHints -> fail("An empty list has no native hints"));
        ctx.renderHints(List.of(omitted), writer, nativeHints -> fail("An omitted hint is never rendered"));

        assertEquals("SELECT /*+ KEPT */ /* replacement */", writer.toText(List.of()).sql());
    }

    @Test
    void preparesBindValuesOutsideOfHints() {
        var query = select(lit(9)).hint("WITH_LITERAL", 10).hint("WITH_PARAMETER", param()).build();
        var prepared = new RenderTestDialect().beforeRender(query, RenderOptions.of(ParameterizationMode.Bind));

        assertEquals(List.of(9), prepared.params());
        assertEquals(query.hints(), assertInstanceOf(SelectQuery.class, prepared.node()).hints());
    }

    private static final class LiteralRenderer implements Renderer<LiteralExpr> {
        @Override
        public void render(LiteralExpr node, RenderContext ctx, SqlWriter w) {
            w.append(ctx.dialect().formatter().format(node.value()));
        }

        @Override
        public Class<LiteralExpr> targetType() {
            return LiteralExpr.class;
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

    private static final class OrdinalParamRenderer implements Renderer<OrdinalParamExpr> {
        @Override
        public void render(OrdinalParamExpr node, RenderContext ctx, SqlWriter w) {
            w.append("$" + node.index());
        }

        @Override
        public Class<OrdinalParamExpr> targetType() {
            return OrdinalParamExpr.class;
        }
    }
}
