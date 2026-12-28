package io.sqm.render.postgresql;

import io.sqm.core.QuoteStyle;
import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.defaults.DefaultSqlWriter;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.RenderContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.hintGroup;
import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.param;
import static io.sqm.dsl.Dsl.qualify;
import static io.sqm.dsl.Dsl.select;
import static io.sqm.dsl.Dsl.statementHint;
import static io.sqm.dsl.Dsl.tbl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HintRendererTest {
    private final RenderContext context = RenderContext.of(new PostgresDialect());

    @Test
    void selectRendersOneCommentForPlainQuotedLiteralAndGroupedArguments() {
        var query = select(col("id")).from(tbl("orders"))
            .hint("SeqScan", id("Order Items", QuoteStyle.DOUBLE_QUOTE))
            .hint("Leading", hintGroup(hintGroup("o", "c"), "s"))
            .hint("Parallel", "orders", 2, "hard")
            .build();

        assertEquals("SELECT /*+ SeqScan(\"Order Items\") Leading(((o c) s)) Parallel(orders 2 hard) */ id FROM orders",
            context.render(query).sql().replaceAll("\\s+", " ").trim());
    }

    @Test
    void listRendererEmitsNothingForEmptyListsAndRejectsUnsupportedDialects() {
        var writer = new DefaultSqlWriter(context);
        context.renderList(StatementHint.class, List.of(), writer);
        assertEquals("", writer.toText(List.of()).sql());

        var old = RenderContext.of(new PostgresDialect(SqlDialectVersion.of(8, 4)));
        var hint = statementHint("SeqScan", "orders");
        assertThrows(UnsupportedDialectFeatureException.class,
            () -> old.renderList(StatementHint.class, List.of(hint), new DefaultSqlWriter(old)));
        assertThrows(UnsupportedDialectFeatureException.class, () -> old.render(hint));
        assertThrows(UnsupportedDialectFeatureException.class, () -> old.render(hintGroup("o", "c")));
    }

    @Test
    void rejectsMalformedNamesAndArgumentsThatCannotBeRenderedInComments() {
        for (var hint : List.of(
            statementHint(id("SeqScan", QuoteStyle.DOUBLE_QUOTE), "orders"),
            statementHint("Bad Name", "orders"),
            statementHint("SeqScan", id("orders*/", QuoteStyle.DOUBLE_QUOTE)),
            statementHint("SeqScan", qualify("sales", "orders")),
            statementHint("Parallel", "orders", param())
        )) {
            assertThrows(UnsupportedDialectFeatureException.class, () -> context.render(hint), hint.name().value());
        }
    }
}
