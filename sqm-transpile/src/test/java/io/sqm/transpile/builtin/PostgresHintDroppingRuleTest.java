package io.sqm.transpile.builtin;

import io.sqm.core.dialect.SqlDialectId;
import io.sqm.transpile.RewriteFidelity;
import io.sqm.transpile.TranspileContext;
import io.sqm.transpile.TranspileOptions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.select;
import static io.sqm.dsl.Dsl.tbl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresHintDroppingRuleTest {
    private static final TranspileContext CONTEXT = new TranspileContext(
        SqlDialectId.POSTGRESQL, SqlDialectId.MYSQL, TranspileOptions.defaults(), Optional.empty(), Optional.empty()
    );

    @Test
    void dropsPostgresHintsWithAnApproximationWarning() {
        var query = select(col("id")).from(tbl("orders")).hint("SeqScan", "orders").build();
        var plain = select(col("id")).from(tbl("orders")).build();

        var result = new PostgresHintDroppingRule().apply(query, CONTEXT);

        assertTrue(result.changed());
        assertEquals(plain, result.statement());
        assertEquals(RewriteFidelity.APPROXIMATE, result.fidelity());
        assertEquals("POSTGRES_HINTS_DROPPED", result.warnings().getFirst().code());
    }

    @Test
    void preservesTheIdentityOfStatementsWithoutHints() {
        var plain = select(col("id")).from(tbl("orders")).build();

        var result = new PostgresHintDroppingRule().apply(plain, CONTEXT);

        assertSame(plain, result.statement());
        assertFalse(result.changed());
        assertTrue(result.warnings().isEmpty());
    }
}
