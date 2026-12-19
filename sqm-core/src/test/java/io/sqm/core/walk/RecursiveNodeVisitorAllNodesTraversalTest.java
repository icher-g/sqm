package io.sqm.core.walk;

import io.sqm.core.ColumnExpr;
import io.sqm.core.ComparisonOperator;
import io.sqm.core.Node;
import io.sqm.core.Query;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static io.sqm.dsl.Dsl.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecursiveNodeVisitorAllNodesTraversalTest {

    @Test
    void walkVisitsRootAndValuesRowsThroughGenericHook() {
        var first = lit(1);
        var second = lit(2);
        var firstRow = row(first);
        var secondRow = row(second);
        var rowList = rows(firstRow, secondRow);
        var values = tbl(rowList).as("v").columnAliases("n");
        var projection = star();
        var query = select(projection).from(values).build();
        var visited = new ArrayList<Node>();
        var visitor = new RecursiveNodeVisitor<String>() {
            @Override
            protected String accept(Node node) {
                if (node != null) {
                    visited.add(node);
                }
                return super.accept(node);
            }

            @Override
            protected String defaultResult() {
                return "visited";
            }
        };

        assertEquals("visited", visitor.walk(query));
        assertNull(visitor.walk(null));
        assertEquals(List.of(query, projection, values, rowList, firstRow, first, secondRow, second), visited);
    }

    @Test
    void selectQuery_covers_most_nodes() {
        var q =
            select(
                kase(when(col("u", "name").gt(10)).then(col("o", "name"))),
                col("o", "status"),
                func("count", col("u", "id"))
                    .over(
                        partition(col("acct_id")),
                        orderBy(col("ts").asc()),
                        rows(preceding(5))
                    ).as("cnt"),
                func("lower", func("sub", col("u", "desc")))
                    .over("w").as("lwr"),
                star(),
                star("o")
            )
                .from(tbl("orders").as("o"))
                .join(inner(tbl("users").as("u")).on(col("u", "sid").eq(col("o", "user_id"))))
                .join(natural(tbl("regions").as("r")))
                .join(cross(tbl("x").as("x1")))
                .join(inner(tbl("y").as("y1")).using("k1", "k2"))
                .where(
                    col("o", "state")
                        .in("A", "B")
                        .and(
                            func("count", col("u", "id")).gt(10)
                        )
                        .and(
                            col("o", "flag").isNull()
                                .or(col("o", "code").like("%ZZ%"))
                                .or(col("o", "user").all(ComparisonOperator.EQ, select(lit(1)).build()))
                        )
                )
                .groupBy(col("u", "user_name"), col("o", "user_status"))
                .having(func("count", col("u", "test")).gt(10))
                .window(
                    window("w", over(partition(col("acct_id")), rows(preceding(1), following(1)))),
                    window("w", over(partition(col("acct_id")), rows(currentRow()))),
                    window("w", over(partition(col("acct_id")), rows(unboundedFollowing()))),
                    window("w", over(partition(col("acct_id")), rows(unboundedPreceding())))
                )
                .orderBy(col("o", "status").desc())
                .limit(100)
                .offset(10)
                .build();

        var v = new RecordingVisitor();
        q.accept(v);

        var expected = Set.of(
            "SelectQuery",
            "ExprSelectItem", "StarSelectItem", "QualifiedStarSelectItem",
            "CaseExpr", "WhenThen",
            "ColumnExpr",
            "FunctionExpr", "PartitionBy", "Def", "Ref", "Preceding", "WindowDef", "Following", "CurrentRow", "UnboundedFollowing", "UnboundedPreceding",
            "LiteralExpr",
            "InPredicate", "AndPredicate", "OrPredicate", "AnyAllPredicate",
            "ComparisonPredicate", "IsNullPredicate", "LikePredicate",
            "GroupBy", "SimpleGroupItem",
            "OrderBy", "OrderItem",
            "LimitOffset",
            "OnJoin", "NaturalJoin", "CrossJoin", "UsingJoin",
            "Table"
        );

        assertTrue(v
                .seen()
                .containsAll(expected),
            () -> "Missing nodes: " + expected
                .stream()
                .filter(e -> !v
                    .seen()
                    .contains(e))
                .toList());
    }

    @Test
    void visitColumnExpr_shouldBeCalled_fromExpressionLeafNodes() {
        Query q =
            select(
                kase(when(col("u", "name").gt(10)).then(col("o", "name"))),
                col("o", "status"),
                func("count", col("u", "id")).as("cnt"),
                func("lower", func("sub", col("u", "desc"))).as("lwr")
            )
                .from(tbl("orders").as("o"))
                .join(
                    inner(tbl("users").as("u")).on(col("u", "sid").eq(col("o", "user_id")))
                )
                .where(col("o", "state").in("A", "B"))
                .groupBy(col("u", "user_name"), col("o", "user_status"))
                .having(func("count", col("u", "test")).gt(10))
                .build();

        var expectedColumns = Set.of("u.name", "o.name", "o.status", "u.id", "u.desc", "u.sid", "o.user_id", "o.state", "u.user_name",
            "o.user_status", "u.test");

        var collector = new RecursiveNodeVisitor<Void>() {
            private final Set<String> columns = new LinkedHashSet<>();

            @Override
            protected Void defaultResult() {
                return null;
            }

            @Override
            public Void visitColumnExpr(ColumnExpr c) {
                columns.add(c.tableAlias() == null ? c.name().value() : c.tableAlias().value() + "." + c.name().value());
                return super.visitColumnExpr(c);
            }
        };

        q.accept(collector);

        assertEquals(expectedColumns, collector.columns);
    }
}

