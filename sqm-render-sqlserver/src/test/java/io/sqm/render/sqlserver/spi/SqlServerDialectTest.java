package io.sqm.render.sqlserver.spi;

import io.sqm.core.ColumnExpr;
import io.sqm.core.QuoteStyle;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.render.ansi.ColumnRefRenderer;
import io.sqm.render.defaults.DefaultOperators;
import io.sqm.render.defaults.DefaultValueFormatter;
import io.sqm.render.sqlserver.Renderers;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlServerDialectTest {

    private final SqlServerDialect dialect = new SqlServerDialect();

    @Test
    void exposesDialectComponents() {
        assertEquals("SQL Server", dialect.name());
        assertInstanceOf(SqlServerIdentifierQuoter.class, dialect.quoter());
        assertInstanceOf(DefaultValueFormatter.class, dialect.formatter());
        assertInstanceOf(DefaultOperators.class, dialect.operators());
        assertInstanceOf(SqlServerBooleans.class, dialect.booleans());
        assertInstanceOf(SqlServerPaginationStyle.class, dialect.paginationStyle());
        assertNotNull(dialect.nullSorting());
        assertNotNull(dialect.renderers());
    }

    @Test
    void allowsIsolatedRendererOverridesForSqlServerDialects() {
        var first = new ColumnRefRenderer();
        var last = new ColumnRefRenderer();
        var version = SqlDialectVersion.of(2019, 0);

        assertSame(last, Renderers.sqlServer(first, last).require(ColumnExpr.class));
        assertSame(last, new SqlServerDialect(last).renderers().require(ColumnExpr.class));
        var versioned = new SqlServerDialect(version, last);
        assertSame(last, versioned.renderers().require(ColumnExpr.class));
        assertFalse(versioned.quoter().supports(QuoteStyle.DOUBLE_QUOTE));
        var quoted = new SqlServerDialect(version, true, last);
        assertSame(last, quoted.renderers().require(ColumnExpr.class));
        assertTrue(quoted.quoter().supports(QuoteStyle.DOUBLE_QUOTE));
        assertNotSame(last, dialect.renderers().require(ColumnExpr.class));
    }
}
