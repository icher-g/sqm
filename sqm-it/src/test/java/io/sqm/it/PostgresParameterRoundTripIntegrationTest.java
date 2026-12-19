package io.sqm.it;

import io.sqm.core.Statement;
import io.sqm.parser.postgresql.spi.PostgresSpecs;
import io.sqm.parser.spi.ParseContext;
import io.sqm.render.postgresql.OrdinalParamExprRenderer;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.RenderContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresParameterRoundTripIntegrationTest {
    private final ParseContext parser = ParseContext.of(new PostgresSpecs());
    private final RenderContext nativeRenderer = RenderContext.of(new PostgresDialect(new OrdinalParamExprRenderer()));
    private final RenderContext jdbcRenderer = RenderContext.of(new PostgresDialect());

    @ParameterizedTest
    @ValueSource(strings = {
        "SELECT id FROM orders WHERE id = $1 OR related_id = $1",
        "SELECT id FROM orders WHERE id = $1 OR related_id = $2",
        "SELECT id FROM orders WHERE id = $12 OR related_id = $3"
    })
    void preservesParameterReferencesWhenReparsed(String sql) {
        var parsed = parser.parse(Statement.class, sql);
        assertTrue(parsed.ok(), parsed.errorMessage());

        var nativeSql = nativeRenderer.render(parsed.value());
        assertEquals(sql, normalize(nativeSql.sql()));
        assertTrue(nativeSql.params().isEmpty());

        var reparsed = parser.parse(Statement.class, nativeSql.sql());
        assertTrue(reparsed.ok(), reparsed.errorMessage());
        assertEquals(parsed.value(), reparsed.value());

        var jdbcSql = jdbcRenderer.render(parsed.value());
        assertEquals("SELECT id FROM orders WHERE id = ? OR related_id = ?", normalize(jdbcSql.sql()));
    }

    private static String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
