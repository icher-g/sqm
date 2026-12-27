package io.sqm.transpile.builtin;

import io.sqm.core.Statement;
import io.sqm.core.dialect.SqlDialectId;
import io.sqm.transpile.RewriteFidelity;
import io.sqm.transpile.TranspileContext;
import io.sqm.transpile.TranspileRuleResult;
import io.sqm.transpile.rule.TranspileRule;

import java.util.Set;

/**
 * Drops pg_hint_plan hints when transpiling to another dialect.
 */
public final class PostgresHintDroppingRule implements TranspileRule {
    /**
     * Creates the PostgreSQL hint-dropping rule.
     */
    public PostgresHintDroppingRule() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String id() {
        return "postgres-hint-dropping";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<SqlDialectId> sourceDialects() {
        return Set.of(SqlDialectId.POSTGRESQL);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<SqlDialectId> targetDialects() {
        return Set.of(SqlDialectId.ANSI, SqlDialectId.MYSQL, SqlDialectId.ORACLE, SqlDialectId.SQLSERVER);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int order() {
        return 100;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TranspileRuleResult apply(Statement statement, TranspileContext context) {
        var rewritten = new HintDroppingTransformer().transform(statement);
        if (rewritten == statement) {
            return TranspileRuleResult.unchanged(statement, "No pg_hint_plan hints detected");
        }
        return TranspileRuleResult.rewrittenWithWarning(
            rewritten,
            RewriteFidelity.APPROXIMATE,
            "POSTGRES_HINTS_DROPPED",
            "pg_hint_plan hints were dropped during transpilation",
            "Dropped pg_hint_plan hints for another dialect"
        );
    }
}
