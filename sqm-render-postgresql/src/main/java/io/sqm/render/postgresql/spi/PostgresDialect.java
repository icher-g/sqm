package io.sqm.render.postgresql.spi;

import io.sqm.core.dialect.DialectCapabilities;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.postgresql.dialect.PostgresCapabilities;
import io.sqm.render.postgresql.Renderers;
import io.sqm.render.spi.*;

/**
 * PostgreSQL-specific SQL rendering dialect implementation.
 */
public class PostgresDialect implements SqlDialect {

    private final IdentifierQuoter quoter = new PostgresIdentifierQuoter();
    private final ValueFormatter formatter = new PostgresValueFormatter(this);
    private final Operators operators = new PostgresOperators();
    private final Booleans booleans = new PostgresBooleans();
    private final NullSorting nullSorting = new PostgresNullSorting();
    private final PaginationStyle paginationStyle = new PostgresPaginationStyle();
    private final RenderersRepository repo;
    private final DialectCapabilities capabilities;

    /**
     * Creates a PostgreSQL dialect for the latest supported major version with JDBC parameter markers.
     */
    public PostgresDialect() {
        this(PostgresCapabilities.latest(), Renderers.postgres());
    }

    /**
     * Creates a PostgreSQL dialect for a specific version with JDBC parameter markers.
     *
     * @param version PostgreSQL version used to evaluate feature availability
     */
    public PostgresDialect(SqlDialectVersion version) {
        this(PostgresCapabilities.of(version), Renderers.postgres());
    }

    /**
     * Creates a PostgreSQL dialect for the latest supported major version with custom renderers.
     *
     * @param renderers custom renderers applied after the defaults in registration order
     */
    public PostgresDialect(Renderer<?>... renderers) {
        this(PostgresCapabilities.latest(), Renderers.postgres(renderers));
    }

    /**
     * Creates a PostgreSQL dialect for a specific version with custom renderers.
     *
     * @param version PostgreSQL version used to evaluate feature availability
     * @param renderers custom renderers applied after the defaults in registration order
     */
    public PostgresDialect(SqlDialectVersion version, Renderer<?>... renderers) {
        this(PostgresCapabilities.of(version), Renderers.postgres(renderers));
    }

    private PostgresDialect(DialectCapabilities capabilities, RenderersRepository repo) {
        this.capabilities = capabilities;
        this.repo = repo;
    }

    /**
     * The name of the dialect. Mostly for the debugging/logging purposes.
     *
     * @return a name of the dialect.
     */
    @Override
    public String name() {
        return "PostgreSQL";
    }

    /**
     * Gets an identifier quoter that decides how identifiers are quoted/qualified.
     *
     * @return a quoter.
     */
    @Override
    public IdentifierQuoter quoter() {
        return quoter;
    }

    /**
     * Gets a value formatter that formats a value into a string.
     *
     * @return a formatter.
     */
    @Override
    public ValueFormatter formatter() {
        return formatter;
    }

    /**
     * Gets operators that customize tokens for arithmetic/comparison/string ops.
     *
     * @return operators.
     */
    @Override
    public Operators operators() {
        return operators;
    }

    /**
        * Gets booleans that define boolean literals and predicate rules.
     *
     * @return booleans.
     */
    @Override
    public Booleans booleans() {
        return booleans;
    }

    /**
     * Gets null sorting definition that provides null ordering policy and emulation.
     *
     * @return null sorting.
     */
    @Override
    public NullSorting nullSorting() {
        return nullSorting;
    }

    /**
     * Gets a pagination style definition.
     *
     * @return a pagination style.
     */
    @Override
    public PaginationStyle paginationStyle() {
        return paginationStyle;
    }

    /**
     * Returns dialect capabilities used for feature gating during rendering.
     *
     * @return dialect capabilities
     */
    @Override
    public DialectCapabilities capabilities() {
        return capabilities;
    }

    /**
     * Gets renderers repository.
     *
     * @return a repository.
     */
    @Override
    public RenderersRepository renderers() {
        return repo;
    }
}
