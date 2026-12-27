package io.sqm.render.ansi;

import io.sqm.core.QuoteStyle;
import io.sqm.core.dialect.DialectCapabilities;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.spi.RenderContext;
import org.junit.jupiter.api.Test;

import static io.sqm.dsl.Dsl.hintGroup;
import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.lit;
import static io.sqm.dsl.Dsl.qualify;
import static io.sqm.dsl.Dsl.statementHint;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HintArgRendererTest {
    @Test
    void rendersAllSupportedArgumentKindsThroughTheRegistry() {
        var context = RenderContext.of(new AnsiDialect() {
            @Override
            public DialectCapabilities capabilities() {
                return feature -> feature == SqlFeature.OPTIMIZER_HINT_COMMENT;
            }
        });
        var hint = statementHint("Example", "orders", id("Order Items", QuoteStyle.DOUBLE_QUOTE),
            qualify("sales", "orders"), lit(42));

        assertEquals("Example(orders, \"Order Items\", sales.orders, 42)", context.render(hint).sql());
        assertEquals("Example", context.render(statementHint("Example")).sql());
        assertThrows(UnsupportedDialectFeatureException.class,
            () -> context.render(statementHint("Example", hintGroup("orders", "items"))));
    }
}
