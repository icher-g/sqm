package io.sqm.render.postgresql;

import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.ParameterizationMode;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.RenderOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static io.sqm.dsl.Dsl.lit;
import static io.sqm.dsl.Dsl.param;
import static io.sqm.dsl.Dsl.select;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdinalParamExprRendererTest {
    private final RenderContext nativeContext = RenderContext.of(new PostgresDialect(new OrdinalParamExprRenderer()));

    @Test
    void preservesExplicitOrdinalsOnlyForOptInDialect() {
        var ordinal = param(12);

        assertEquals("$12", nativeContext.render(ordinal).sql());
        assertEquals("?", RenderContext.of(new PostgresDialect()).render(ordinal).sql());
        assertEquals("?", RenderContext.of(new AnsiDialect()).render(ordinal).sql());
        assertEquals("?", nativeContext.render(param()).sql());
        assertEquals("?", nativeContext.render(param("name")).sql());
    }

    @Test
    void supportsNativeOrdinalsWithExplicitPostgresVersion() {
        var dialect = new PostgresDialect(SqlDialectVersion.of(16, 0), new OrdinalParamExprRenderer());

        assertFalse(dialect.capabilities().supports(SqlFeature.JSON_TABLE));
        assertEquals("$1", RenderContext.of(dialect).render(param(1)).sql());
    }

    @Test
    void bindModeRendersGeneratedOrdinalsAndReturnsValuesInOrder() {
        var query = select(lit(12), lit(34)).build();
        var options = RenderOptions.of(ParameterizationMode.Bind);

        var nativeSql = nativeContext.render(query, options);
        var jdbcSql = RenderContext.of(new PostgresDialect()).render(query, options);

        assertEquals("SELECT $1, $2", nativeSql.sql().replaceAll("\\s+", " ").trim());
        assertEquals("SELECT ?, ?", jdbcSql.sql().replaceAll("\\s+", " ").trim());
        assertEquals(List.of(12, 34), nativeSql.params());
        assertEquals(nativeSql.params(), jdbcSql.params());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveNativeOrdinals(int index) {
        assertThrows(IllegalArgumentException.class, () -> nativeContext.render(param(index)));
    }
}
