package io.sqm.parser.postgresql;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QuoteStyle;
import io.sqm.core.Statement;
import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.parser.ansi.AnsiSpecs;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.postgresql.spi.PostgresSpecs;
import io.sqm.parser.spi.ListParser;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;
import io.sqm.parser.spi.ParsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Objects;

import static io.sqm.dsl.Dsl.hintGroup;
import static io.sqm.dsl.Dsl.id;
import static io.sqm.dsl.Dsl.statementHint;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelectQueryHintParserTest {
    private final ParseContext parser = ParseContext.of(new PostgresSpecs());

    @ParameterizedTest
    @ValueSource(strings = {
        "/*+ SeqScan(orders) */ SELECT id FROM orders;",
        "SELECT /*+ SeqScan(orders) */ id FROM orders;"
    })
    void parsesLeadingAndInlineHintComments(String sql) {
        var result = parser.parse(Statement.class, sql);

        assertTrue(result.ok(), result.errorMessage());
        assertEquals(List.of(statementHint("SeqScan", "orders")), result.value().hints());
    }

    @Test
    void selectUsesRegisteredListAndIndividualHintParsers() {
        var singleParser = new StatementHintParser();
        var listParser = new StatementHintListParser();
        var extraHint = statementHint("ListOverride");
        var rewrittenHint = statementHint("HintOverride", "parsed_orders");
        var repository = io.sqm.parser.ansi.Parsers.ansiCopy()
            .register(new SelectQueryParser())
            .register(new HintArgParser())
            .register(new IdentifierHintArgParser() {
                @Override
                public ParseResult<IdentifierHintArg> parse(Cursor cursor, ParseContext context) {
                    var result = super.parse(cursor, context);
                    return result.isError() ? result : ParseResult.ok(IdentifierHintArg.of(id("parsed_" + result.value().value().value())));
                }
            })
            .register(new Parser<StatementHint>() {
                @Override
                public Class<StatementHint> targetType() {
                    return StatementHint.class;
                }

                @Override
                public ParseResult<StatementHint> parse(Cursor cursor, ParseContext context) {
                    var result = singleParser.parse(cursor, context);
                    return result.isError() ? result
                        : ParseResult.ok(statementHint("HintOverride", result.value().args().toArray()));
                }
            })
            .registerListParser(new ListParser<StatementHint>() {
                @Override
                public Class<StatementHint> elementType() {
                    return StatementHint.class;
                }

                @Override
                public ParseResult<List<StatementHint>> parse(Cursor cursor, ParseContext context) {
                    var result = listParser.parse(cursor, context);
                    return result.isError() ? result : ParseResult.ok(List.of(result.value().getFirst(), extraHint));
                }
            });
        var customParser = ParseContext.of(new PostgresSpecs() {
            @Override
            public ParsersRepository parsers() {
                return repository;
            }
        });

        var result = customParser.parse(Statement.class, "SELECT /*+ SeqScan(orders) */ id FROM orders");

        assertTrue(result.ok(), result.errorMessage());
        assertEquals(List.of(rewrittenHint, extraHint), result.value().hints());
    }

    @Test
    void parsesQuotedArgumentsJoinPairsAndWhitespaceSeparatedHints() {
        var result = parser.parse(Statement.class,
            "SELECT /*+ IndexScan(\"Order Items\" idx_a idx_b)\n"
                + "Leading(((a b) c)) Rows(a b +10) */ id FROM orders");

        assertTrue(result.ok(), result.errorMessage());
        assertEquals(List.of(
            statementHint("IndexScan", id("Order Items", QuoteStyle.DOUBLE_QUOTE), "idx_a", "idx_b"),
            statementHint("Leading", hintGroup(hintGroup("a", "b"), "c")),
            statementHint("Rows", "a", "b", "+10")
        ), result.value().hints());
    }

    @Test
    void parsesUnrecognizedHintsUsingTheSameArgumentGrammar() {
        var result = parser.parse(Statement.class, "SELECT /*+ FutureHint((orders idx_a idx_b)) Trace() */ id FROM orders");

        assertTrue(result.ok(), result.errorMessage());
        assertEquals(List.of(
            statementHint("FutureHint", hintGroup("orders", "idx_a", "idx_b")),
            statementHint("Trace")
        ), result.value().hints());
    }

    @Test
    void standaloneNumericArgumentRemainsAHintWord() {
        var result = parser.parse(IdentifierHintArg.class, "42");

        assertTrue(result.ok(), result.errorMessage());
        assertEquals(HintArg.identifier("42"), result.value());
    }

    @Test
    void individualHintParsersRejectVersionsWithoutOptimizerComments() {
        var old = ParseContext.of(new PostgresSpecs(SqlDialectVersion.of(8, 4)));

        assertTrue(old.parse(StatementHint.class, "SeqScan(orders)").isError());
        assertTrue(old.parse(GroupedHintArg.class, "(a b)").isError());
    }

    @Test
    void ordinaryCommentsDoNotCreateHints() {
        var result = parser.parse(Statement.class,
            "/* SeqScan(orders) */ SELECT /* IndexScan(orders idx) */ id FROM orders");

        assertTrue(result.ok(), result.errorMessage());
        assertTrue(result.value().hints().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "SELECT /*+ */ id FROM orders",
        "SELECT /*+ SeqScan(orders */ id FROM orders",
        "SELECT /*+ SeqScan(\"orders) */ id FROM orders",
        "/*+ Leading((a \"\")) */ SELECT id FROM orders",
        "SELECT /*+ \"SeqScan\"(orders) */ id FROM orders",
        "SELECT /*+ FutureHint(()) */ id FROM orders",
        "/*+ SeqScan(orders) */ SELECT /*+ SeqScan(orders) */ id FROM orders",
        "SELECT /*+ SeqScan(orders) */ /*+ NoSeqScan(orders) */ id FROM orders"
    })
    void rejectsInvalidHintComments(String sql) {
        var result = parser.parse(Statement.class, sql);

        assertTrue(result.isError());
        assertTrue(Objects.requireNonNull(result.errorMessage()).contains("hint"), result.errorMessage());
    }

    @Test
    void parserRegistrationIsSpecificToPostgres() {
        var sql = "SELECT /*+ SeqScan(orders) */ id FROM orders";

        assertTrue(parser.parse(Statement.class, sql).ok());
        assertFalse(ParseContext.of(new AnsiSpecs()).parse(Statement.class, sql).ok());
        assertFalse(ParseContext.of(new PostgresSpecs(SqlDialectVersion.of(8, 4))).parse(Statement.class, sql).ok());
    }
}
