package io.sqm.parser.mysql;

import io.sqm.core.ExpressionHintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QualifiedNameHintArg;
import io.sqm.core.Statement;
import io.sqm.parser.mysql.spi.MySqlSpecs;
import io.sqm.parser.spi.ParseContext;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MySqlHintParserSupportTest {

    @Test
    void parsesMultipleHintsFromSingleCommentWithTypedArgs() {
        var ctx = ParseContext.of(new MySqlSpecs());

        var hints = MySqlHintParserSupport.parseCommentHints(
            "MAX_EXECUTION_TIME(1000) BKA(users) NO_RANGE_OPTIMIZATION(app.users)",
            ctx
        );

        assertEquals(3, hints.size());
        assertEquals("MAX_EXECUTION_TIME", hints.get(0).name().value());
        assertEquals(1000L, assertInstanceOf(ExpressionHintArg.class, hints.get(0).args().getFirst()).value()
            .matchExpression().literal(l -> l.value()).orElseThrow(() -> new AssertionError("expected literal hint arg")));
        assertEquals("BKA", hints.get(1).name().value());
        assertEquals("users", assertInstanceOf(IdentifierHintArg.class, hints.get(1).args().getFirst()).value().value());
        assertEquals(
            java.util.List.of("app", "users"),
            assertInstanceOf(QualifiedNameHintArg.class, hints.get(2).args().getFirst()).value().values()
        );
    }

    @Test
    void preservesMysqlSpecificRawAssignmentLikeHintArgs() {
        var ctx = ParseContext.of(new MySqlSpecs());

        var hints = MySqlHintParserSupport.parseCommentHints("SET_VAR(sort_buffer_size=16M)", ctx);

        assertEquals(1, hints.size());
        assertEquals("SET_VAR", hints.getFirst().name().value());
        assertEquals("sort_buffer_size=16M", assertInstanceOf(IdentifierHintArg.class, hints.getFirst().args().getFirst()).value().value());
    }

    @Test
    void parsesDecimalAndStringLiteralHintArgs() {
        var ctx = ParseContext.of(new MySqlSpecs());

        var hints = MySqlHintParserSupport.parseCommentHints("MAX_EXECUTION_TIME(12.5) QB_NAME('main')", ctx);

        assertEquals(2, hints.size());
        assertEquals(
            new BigDecimal("12.5"),
            assertInstanceOf(ExpressionHintArg.class, hints.getFirst().args().getFirst()).value()
                .matchExpression().literal(l -> l.value()).orElseThrow(() -> new AssertionError("expected decimal literal"))
        );
        assertEquals(
            "main",
            assertInstanceOf(ExpressionHintArg.class, hints.get(1).args().getFirst()).value()
                .matchExpression().literal(l -> l.value()).orElseThrow(() -> new AssertionError("expected string literal"))
        );
    }

    @Test
    void preservesNumbersBeyondTheLongRangeAndParsesCompoundExpressions() {
        var ctx = ParseContext.of(new MySqlSpecs());
        var hints = MySqlHintParserSupport.parseCommentHints("LimitHint(9223372036854775808, 1+2)", ctx);
        var arguments = hints.getFirst().args();

        assertEquals(new BigDecimal("9223372036854775808"),
            assertInstanceOf(ExpressionHintArg.class, arguments.get(0)).value()
                .matchExpression().literal(l -> l.value()).orElseThrow(() -> new Exception()));
        assertTrue(assertInstanceOf(ExpressionHintArg.class, arguments.get(1)).value()
            .<Boolean>matchExpression().arithmetic(a -> true).orElse(false));
    }

    @Test
    void rejectsMissingTableIndexArgument() {
        var ctx = ParseContext.of(new MySqlSpecs());
        var result = ctx.parse(Statement.class, "SELECT * FROM orders USE INDEX ()");

        assertTrue(result.isError());
        assertTrue(Objects.requireNonNull(result.errorMessage()).contains("Expected hint argument"), result.errorMessage());
    }

    @Test
    void rejectsMissingHintArg() {
        var ctx = ParseContext.of(new MySqlSpecs());

        assertThrows(IllegalArgumentException.class, () -> MySqlHintParserSupport.parseCommentHints("BKA(,)", ctx));
    }

    @Test
    void mapsIndexHintNamesAndRejectsUnknownScopes() {
        assertEquals("USE_INDEX", MySqlHintParserSupport.indexHintName("USE", ""));
        assertEquals("FORCE_INDEX_FOR_ORDER_BY", MySqlHintParserSupport.indexHintName("FORCE", "ORDER_BY"));
        assertThrows(IllegalArgumentException.class, () -> MySqlHintParserSupport.indexHintName("USE", "WINDOW"));
    }
}
