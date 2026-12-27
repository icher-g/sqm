package io.sqm.render.mysql;

import io.sqm.core.IdentifierHintArg;
import io.sqm.core.QualifiedName;
import io.sqm.core.TableHint;
import io.sqm.dsl.Dsl;
import io.sqm.render.SqlWriter;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.spi.RenderContext;
import org.junit.jupiter.api.Test;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.select;
import static io.sqm.dsl.Dsl.tableHint;
import static io.sqm.dsl.Dsl.tbl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MySqlHintRenderSupportTest {

    @Test
    void rendersMixedHintArgKinds() {
        var ctx = RenderContext.of(new MySqlDialect());
        var hint = tableHint("USE_INDEX", "order index", QualifiedName.of("app", "users"), 1000);

        assertEquals("USE INDEX (`order index`, app.users, 1000)", ctx.render(hint).sql());
    }

    @Test
    void quotesIndexNamesAndPreservesOptimizerAssignmentsInTheSameQuery() {
        var argument = "sort_buffer_size=16M";
        var query = select(col("id"))
            .hint("SET_VAR", argument)
            .from(tbl("orders").useIndex(argument))
            .build();

        var sql = RenderContext.of(new MySqlDialect()).render(query).sql();

        assertEquals("SELECT /*+ SET_VAR(sort_buffer_size=16M) */ id FROM orders USE INDEX (`sort_buffer_size=16M`)",
            sql.replaceAll("\\s+", " ").trim());
    }

    @Test
    void passesTheOriginalIndexArgumentToTheRegisteredRenderer() {
        var hint = tableHint("USE_INDEX", "order index");
        var dialect = new MySqlDialect(new IdentifierHintArgRenderer() {
            @Override
            public void render(IdentifierHintArg arg, RenderContext context, SqlWriter writer) {
                assertSame(hint.args().getFirst(), arg);
                super.render(arg, context, writer);
            }
        });

        assertEquals("USE INDEX (`order index`)", RenderContext.of(dialect).render(hint).sql());
    }

    @Test
    void classifiesAndMapsMysqlTableHintFamilies() {
        var useIndex = TableHint.of("USE_INDEX", "idx_users_name");
        var forceOrderBy = TableHint.of("FORCE_INDEX_FOR_ORDER_BY", "idx_users_name");

        assertTrue(MySqlHintRenderSupport.isIndexHint(useIndex));
        assertFalse(MySqlHintRenderSupport.isIndexHint(TableHint.of("NOLOCK")));
        assertTrue(MySqlHintRenderSupport.isSqlServerLockHint(TableHint.of("HOLDLOCK")));
        assertFalse(MySqlHintRenderSupport.isSqlServerLockHint(useIndex));
        assertEquals("USE", MySqlHintRenderSupport.indexHintKeyword(useIndex));
        assertEquals("FORCE", MySqlHintRenderSupport.indexHintKeyword(forceOrderBy));
        assertNull(MySqlHintRenderSupport.indexHintScope(useIndex));
        assertEquals("ORDER BY", MySqlHintRenderSupport.indexHintScope(forceOrderBy));
    }

    @Test
    void rejectsUnsupportedIndexHintKeywordFamilies() {
        assertThrows(IllegalArgumentException.class, () -> MySqlHintRenderSupport.indexHintKeyword(TableHint.of("INDEX", "idx_users_name")));
    }

    @Test
    void renderHintProducesCanonicalMysqlHintText() {
        var ctx = RenderContext.of(new MySqlDialect());

        var sql = ctx.render(Dsl.statementHint("QUALIFIED_HINT", QualifiedName.of("app", "users"), Dsl.lit("x"))).sql();

        assertEquals("QUALIFIED_HINT(app.users, 'x')", sql);
    }
}
