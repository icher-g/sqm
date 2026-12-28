package io.sqm.core.postgresql.dialect;

import io.sqm.core.HintArg;
import io.sqm.core.QuoteStyle;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.lit;
import static io.sqm.dsl.Dsl.param;
import static io.sqm.dsl.Dsl.qualify;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresHintSyntaxTest {
    @Test
    void recognizesUnquotedHintNames() {
        assertTrue(PostgresHintSyntax.isHintName("FutureHint_2"));
        assertFalse(PostgresHintSyntax.isHintName("2Fast"));
        assertFalse(PostgresHintSyntax.isHintName("Future Hint"));
    }

    @Test
    void acceptsOnlySafeHintTokens() {
        for (var value : List.of("orders", "+10", id("Order Items", QuoteStyle.DOUBLE_QUOTE),
            lit(true), lit(new BigDecimal("1.2E-7")))) {
            assertTrue(PostgresHintSyntax.isWord(HintArg.from(value)), value.toString());
        }
        for (var value : List.of("Order Items", "orders/*", "orders*/", "orders\0",
            id("orders", QuoteStyle.BACKTICK), id("orders*/", QuoteStyle.DOUBLE_QUOTE),
            lit("orders"), lit(Double.NaN), param(), qualify("sales", "orders"))) {
            assertFalse(PostgresHintSyntax.isWord(HintArg.from(value)), value.toString());
        }
    }
}
