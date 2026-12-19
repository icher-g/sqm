package io.sqm.render.postgresql.spi;

import io.sqm.core.CastExpr;
import io.sqm.core.NamedParamExpr;
import io.sqm.core.OrdinalParamExpr;
import io.sqm.render.ansi.NamedParamExprRenderer;
import io.sqm.render.postgresql.CastExprRenderer;
import io.sqm.render.postgresql.OrdinalParamExprRenderer;
import io.sqm.render.postgresql.Renderers;
import io.sqm.render.spi.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class PostgresDialectTest {

    private final PostgresDialect dialect = new PostgresDialect();

    @Test
    void exposesDialectComponents() {
        assertEquals("PostgreSQL", dialect.name());
        assertInstanceOf(PostgresIdentifierQuoter.class, dialect.quoter());
        assertInstanceOf(PostgresValueFormatter.class, dialect.formatter());
        assertInstanceOf(PostgresOperators.class, dialect.operators());
        assertInstanceOf(PostgresBooleans.class, dialect.booleans());
        assertInstanceOf(PostgresNullSorting.class, dialect.nullSorting());
        assertInstanceOf(PostgresPaginationStyle.class, dialect.paginationStyle());
        assertNotNull(dialect.renderers());
    }

    @Test
    void appliesMultipleOverridesInOrderToAnIsolatedRepository() {
        var named = new NamedParamExprRenderer();
        var firstOrdinal = new OrdinalParamExprRenderer();
        var lastOrdinal = new OrdinalParamExprRenderer();
        var renderers = Renderers.postgres(firstOrdinal, named, lastOrdinal);
        var otherRenderers = new PostgresDialect(firstOrdinal).renderers();

        assertSame(lastOrdinal, renderers.require(OrdinalParamExpr.class));
        assertSame(named, renderers.require(NamedParamExpr.class));
        assertInstanceOf(CastExprRenderer.class, renderers.require(CastExpr.class));
        assertSame(firstOrdinal, otherRenderers.require(OrdinalParamExpr.class));
        assertNotSame(named, otherRenderers.require(NamedParamExpr.class));
        assertNotSame(lastOrdinal, dialect.renderers().require(OrdinalParamExpr.class));
    }
}
