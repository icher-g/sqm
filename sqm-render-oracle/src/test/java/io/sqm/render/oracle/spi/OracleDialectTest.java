package io.sqm.render.oracle.spi;

import io.sqm.core.ColumnExpr;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.render.ansi.ColumnRefRenderer;
import io.sqm.render.defaults.DefaultOperators;
import io.sqm.render.defaults.DefaultValueFormatter;
import io.sqm.render.oracle.Renderers;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OracleDialectTest {
    private final OracleDialect dialect = new OracleDialect();

    @Test
    void exposesDialectComponents() {
        assertEquals("Oracle", dialect.name());
        assertInstanceOf(OracleIdentifierQuoter.class, dialect.quoter());
        assertInstanceOf(DefaultValueFormatter.class, dialect.formatter());
        assertInstanceOf(DefaultOperators.class, dialect.operators());
        assertInstanceOf(OracleBooleans.class, dialect.booleans());
        assertInstanceOf(OraclePaginationStyle.class, dialect.paginationStyle());
        assertNotNull(dialect.nullSorting());
        assertNotNull(dialect.renderers());
    }

    @Test
    void exposesVersionedOracleCapabilities() {
        var oracle11 = new OracleDialect(SqlDialectVersion.of(11, 2));
        var oracle19 = new OracleDialect(SqlDialectVersion.of(19, 0));

        assertFalse(oracle11.capabilities().supports(SqlFeature.LATERAL));
        assertTrue(oracle19.capabilities().supports(SqlFeature.LATERAL));
    }

    @Test
    void allowsIsolatedRendererOverridesForOracleDialects() {
        var first = new ColumnRefRenderer();
        var last = new ColumnRefRenderer();
        var repo = Renderers.oracle(first, last);

        assertSame(last, repo.require(ColumnExpr.class));
        assertSame(last, new OracleDialect(last).renderers().require(ColumnExpr.class));
        var versioned = new OracleDialect(SqlDialectVersion.of(11, 2), last);
        assertSame(last, versioned.renderers().require(ColumnExpr.class));
        assertFalse(versioned.capabilities().supports(SqlFeature.LATERAL));
        assertNotSame(last, dialect.renderers().require(ColumnExpr.class));
    }
}
