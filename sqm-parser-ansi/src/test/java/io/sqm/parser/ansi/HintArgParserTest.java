package io.sqm.parser.ansi;

import io.sqm.core.ExpressionHintArg;
import io.sqm.core.GroupedHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QualifiedNameHintArg;
import io.sqm.core.QuoteStyle;
import io.sqm.core.StatementHint;
import io.sqm.parser.spi.ParseContext;
import org.junit.jupiter.api.Test;

import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.lit;
import static io.sqm.dsl.Dsl.qualify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HintArgParserTest {
    private final ParseContext parser = ParseContext.of(new AnsiSpecs());

    @Test
    void parsesRegisteredHintArgumentTypes() {
        assertEquals(HintArg.identifier(id("Order Items", QuoteStyle.DOUBLE_QUOTE)),
            parser.parse(IdentifierHintArg.class, "\"Order Items\"").value());
        assertEquals(HintArg.qualifiedName(qualify("sales", "orders")),
            parser.parse(QualifiedNameHintArg.class, "sales.orders").value());
        assertEquals(HintArg.expression(lit("fast")),
            parser.parse(ExpressionHintArg.class, "'fast'").value());
    }

    @Test
    void rejectsMalformedHintArgumentsAndUnsupportedHintSyntax() {
        assertTrue(parser.parse(IdentifierHintArg.class, "\"\"").isError());
        assertTrue(parser.parse(ExpressionHintArg.class, ")").isError());
        assertTrue(parser.parse(QualifiedNameHintArg.class, "sales.").isError());
        assertTrue(parser.parse(GroupedHintArg.class, "(a b)").isError());
        assertTrue(parser.parse(StatementHint.class, "SeqScan(orders)").isError());
    }
}
