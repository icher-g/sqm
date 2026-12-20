package io.sqm.render.mysql.spi;

import io.sqm.core.ColumnExpr;
import io.sqm.core.QuoteStyle;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.render.ansi.ColumnRefRenderer;
import io.sqm.render.ansi.spi.AnsiBooleans;
import io.sqm.render.ansi.spi.AnsiNullSorting;
import io.sqm.render.defaults.DefaultValueFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MySqlDialectTest {

    private final MySqlDialect dialect = new MySqlDialect();

    @Test
    void exposesDialectComponents() {
        assertEquals("MySQL", dialect.name());
        assertInstanceOf(MySqlIdentifierQuoter.class, dialect.quoter());
        assertInstanceOf(DefaultValueFormatter.class, dialect.formatter());
        assertInstanceOf(MySqlOperators.class, dialect.operators());
        assertInstanceOf(AnsiBooleans.class, dialect.booleans());
        assertEquals("<=>", dialect.operators().nullSafeEq());
        assertInstanceOf(AnsiNullSorting.class, dialect.nullSorting());
        assertInstanceOf(MySqlPaginationStyle.class, dialect.paginationStyle());
        assertNotNull(dialect.renderers());
        assertNotNull(dialect.capabilities());
        assertTrue(dialect.capabilities().supports(SqlFeature.LATERAL));
    }

    @Test
    void constructors_with_version_and_ansi_mode_are_usable() {
        var versioned = new MySqlDialect(SqlDialectVersion.of(8, 0));
        var ansiQuotes = new MySqlDialect(SqlDialectVersion.of(8, 0), true);
        var normalized = new MySqlDialect(
            SqlDialectVersion.of(8, 0),
            MySqlOptimizerHintNormalizationPolicy.NORMALIZE_WHITESPACE
        );

        assertEquals("MySQL", versioned.name());
        assertTrue(ansiQuotes.quoter().supports(QuoteStyle.DOUBLE_QUOTE));
        assertEquals(
            MySqlOptimizerHintNormalizationPolicy.NORMALIZE_WHITESPACE,
            normalized.optimizerHintNormalizationPolicy()
        );
    }

    @Test
    void acceptsRendererOverridesForAnExplicitVersion() {
        var renderer = new ColumnRefRenderer();
        var configured = new MySqlDialect(SqlDialectVersion.of(8, 0, 13), renderer);

        assertSame(renderer, configured.renderers().require(ColumnExpr.class));
        assertFalse(configured.capabilities().supports(SqlFeature.LATERAL));
        assertNotSame(renderer, dialect.renderers().require(ColumnExpr.class));
    }
}


