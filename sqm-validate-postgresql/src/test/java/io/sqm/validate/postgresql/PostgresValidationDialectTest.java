package io.sqm.validate.postgresql;

import io.sqm.catalog.model.CatalogColumn;
import io.sqm.catalog.model.CatalogSchema;
import io.sqm.catalog.model.CatalogTable;
import io.sqm.catalog.model.CatalogType;
import io.sqm.core.CteDef;
import io.sqm.core.MergeStatement;
import io.sqm.core.Query;
import io.sqm.core.QuoteStyle;
import io.sqm.core.dialect.SqlDialectVersion;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.validate.api.ValidationProblem;
import io.sqm.validate.schema.SchemaStatementValidator;
import io.sqm.validate.postgresql.rule.PostgresStatementHintValidationRule;
import io.sqm.validate.schema.internal.SchemaValidationContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.sqm.dsl.Dsl.*;
import static org.junit.jupiter.api.Assertions.*;

class PostgresValidationDialectTest {
    // Touch file to force test recompilation after Dsl.select(...) return-type refactor.
    private static final CatalogSchema SCHEMA = CatalogSchema.of(
        CatalogTable.of("public", "users",
            CatalogColumn.of("id", CatalogType.LONG),
            CatalogColumn.of("name", CatalogType.STRING)
        ),
        CatalogTable.of("public", "sales",
            CatalogColumn.of("amount", CatalogType.DECIMAL),
            CatalogColumn.of("quarter", CatalogType.STRING),
            CatalogColumn.of("q1", CatalogType.DECIMAL),
            CatalogColumn.of("q2", CatalogType.DECIMAL)
        )
    );

    private static boolean hasUnsupportedFeature(List<ValidationProblem> problems, String clausePath) {
        return problems.stream().anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
            && clausePath.equals(p.clausePath()));
    }

    @Test
    void validate_acceptsAggregateInputOrderByOnKnownAggregate() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        Query query = select(func("array_agg", col("u", "name")).orderBy(col("u", "name")))
            .from(tbl("users").as("u"))
            .build();

        var result = validator.validate(query);

        assertTrue(result.ok());
    }

    @Test
    void validate_acceptsAnyAllExpressionSource() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .where(col("u", "id").eqAny(col("u", "name")))
            .build();

        var result = validator.validate(query);

        assertFalse(result.problems().stream().anyMatch(problem ->
            problem.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "predicate.any_all.source".equals(problem.clausePath())
        ));
    }

    @Test
    void validate_acceptsSequenceValueExpressions() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        Query query = select(currentValue("users_seq"))
            .from(tbl("users"))
            .build();

        var result = validator.validate(query);

        assertFalse(result.problems().stream().anyMatch(problem ->
            problem.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "expression.sequence_value".equals(problem.clausePath())
        ));
    }

    @Test
    void validate_reportsUnsupportedPivotAndUnpivotTables() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        var pivotQuery = select(star())
            .from(pivot(
                tbl("sales"),
                List.of(pivotMeasure(func("sum", col("amount")))),
                col("quarter"),
                pivotValue(lit("Q1"))))
            .build();
        var unpivotQuery = select(star())
            .from(unpivot(
                tbl("sales"),
                "amount",
                "quarter",
                unpivotInput("q1", lit("q1")), unpivotInput("q2", lit("q2"))))
            .build();

        assertTrue(hasUnsupportedFeature(validator.validate(pivotQuery).problems(), "from.pivot"));
        assertTrue(hasUnsupportedFeature(validator.validate(unpivotQuery).problems(), "from.unpivot"));
    }

    @Test
    void validate_reportsAggregateInputOrderByOnKnownNonAggregate() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        Query query = select(func("lower", col("u", "name")).orderBy(col("u", "name")))
            .from(tbl("users").as("u"))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(problem -> problem.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "function.orderBy".equals(problem.clausePath())));
    }

    @Test
    void validate_reportsUnsupportedLateralInPostgres90() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(9, 0)));
        Query query = select(star()).from(tbl("users").lateral()).build();

        var result = validator.validate(query);

        assertTrue(hasUnsupportedFeature(result.problems(), "from.lateral"));
    }

    @Test
    void validate_reportsUnsupportedWithOrdinalityInPostgres93() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(9, 3)));
        Query query = select(star())
            .from(tbl(func("unnest", array(lit(1L)))).as("u").withOrdinality())
            .build();

        var result = validator.validate(query);

        assertTrue(hasUnsupportedFeature(result.problems(), "from.function"));
    }

    @Test
    void validate_reportsUnsupportedCteMaterializationInPostgres90() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(9, 0)));
        Query query = with(
            cte(
                "u",
                select(col("id")).from(tbl("users")).build(),
                List.of("id"),
                CteDef.Materialization.MATERIALIZED
            )
        ).body(select(col("u", "id")).from(tbl("u").as("u")).build());

        var result = validator.validate(query);

        assertTrue(hasUnsupportedFeature(result.problems(), "with.cte"));
    }

    @Test
    void validate_reportsUnsupportedLockModeInPostgres90() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(9, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .lockFor(keyShare(), List.of(), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(hasUnsupportedFeature(result.problems(), "select.lock"));
    }

    @Test
    void validate_reportsUnsupportedGroupingSetsInPostgres90() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(9, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .groupBy(groupingSets(col("u", "id")))
            .build();

        var result = validator.validate(query);

        assertTrue(hasUnsupportedFeature(result.problems(), "select.group_by"));
    }

    @Test
    void validate_acceptsPostgres12Features() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = with(
            cte(
                "u",
                select(col("id")).from(tbl("users")).build(),
                List.of("id"),
                CteDef.Materialization.MATERIALIZED
            )
        ).body(
            select(star())
                .from(tbl("u").as("u").lateral())
                .lockFor(keyShare(), List.of(), false, false)
                .build()
        );

        var result = validator.validate(query);

        assertFalse(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED));
    }

    @Test
    void validate_reportsPostgresFunctionSignatureMismatch() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(func("generate_series", lit("a"), lit("b")))
            .from(tbl("users").as("u"))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.FUNCTION_SIGNATURE_MISMATCH
                && "function.call".equals(p.clausePath())));
    }

    @Test
    void validate_usesPostgresFunctionReturnTypeForLimitInference() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .limit(func("to_jsonb", col("u", "id")))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.LIMIT_OFFSET_INVALID));
    }

    @Test
    void validate_reportsDistinctOnLeftmostOrderByMismatch() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "name"), col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "name")))
            .orderBy(col("u", "id"))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DISTINCT_ON_ORDER_BY_MISMATCH
                && "distinct".equals(p.clausePath())));
    }

    @Test
    void validate_reportsDistinctOnOrderByOrdinalOutOfRange() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "name"), col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "name")))
            .orderBy(3)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DISTINCT_ON_ORDER_BY_MISMATCH
                && "distinct".equals(p.clausePath())));
    }

    @Test
    void validate_reportsDistinctOnOrderByOrdinalPointingToNonExpressionSelectItem() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star(), col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "id")))
            .orderBy(1)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DISTINCT_ON_ORDER_BY_MISMATCH
                && "distinct".equals(p.clausePath())));
    }

    @Test
    void validate_acceptsDistinctOnWithMatchingLeftmostOrderBy() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "name"), col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "name")))
            .orderBy(col("u", "name"), col("u", "id"))
            .build();

        var result = validator.validate(query);

        assertFalse(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DISTINCT_ON_ORDER_BY_MISMATCH));
    }

    @Test
    void validate_acceptsDistinctOnWithMatchingOrderByOrdinal() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "name"), col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "name")))
            .orderBy(1, 2)
            .build();

        var result = validator.validate(query);

        assertFalse(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DISTINCT_ON_ORDER_BY_MISMATCH));
    }

    @Test
    void validate_reportsInvalidOrderByUsingWithDirection() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .orderBy(col("u", "id").using(">").asc())
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.order".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLateralBaseTableInSupportedVersion() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star()).from(tbl("users").lateral()).build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "from.lateral".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockingWithDistinct() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .distinct(distinctOn(col("u", "id")))
            .lockFor(update(), List.of(), false, false).build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockingWithGroupBy() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .groupBy(col("u", "id"))
            .lockFor(update(), List.of(), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockingWithWindowClause() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .window(window("w", partition(col("u", "id"))))
            .lockFor(update(), List.of(), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockingWithoutFrom() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(lit(1L))
            .lockFor(update(), List.of(), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidOrderByUsingBlankOperator() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(col("u", "id"))
            .from(tbl("users").as("u"))
            .orderBy(col("u", "id").using(" "))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.order".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidNestedLateralWrappers() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star()).from(tbl("users").lateral().lateral()).build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "from.lateral".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidDuplicateLockTargets() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .lockFor(update(), ofTables("u", "u"), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockTargetOnNullableSideOfLeftJoin() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .join(left(tbl("users").as("o")).on(col("o", "id").eq(col("u", "id"))))
            .lockFor(update(), ofTables("o"), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockTargetOnNullableSideOfRightJoin() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .join(right(tbl("users").as("o")).on(col("o", "id").eq(col("u", "id"))))
            .lockFor(update(), ofTables("u"), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_reportsInvalidLockTargetOnNullableSideOfFullJoin() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(12, 0)));
        Query query = select(star())
            .from(tbl("users").as("u"))
            .join(full(tbl("users").as("o")).on(col("o", "id").eq(col("u", "id"))))
            .lockFor(update(), ofTables("u"), false, false)
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_CLAUSE_INVALID
                && "select.lock".equals(p.clausePath())));
    }

    @Test
    void validate_acceptsPgHintPlanSelectHints() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        var query = select(col("id")).from(tbl("users"))
            .hint("SeqScan", "users")
            .hint("IndexScan", "users", "idx_users")
            .hint("HashJoin", "u", "s")
            .hint("Leading", hintGroup(hintGroup("u", "s"), "t"))
            .hint("Leading", "u", "s")
            .hint("Parallel", "users", 2, "hard")
            .hint("Parallel", "users", 0)
            .hint("Parallel", "users", "2", "soft")
            .hint("Rows", "u", "s", "+10")
            .hint("Set", "enable_hashjoin", "off")
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().isEmpty(), result.problems().toString());
    }

    @Test
    void validate_reportsInvalidArgumentsForRecognizedHints() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of());
        var query = select(col("id")).from(tbl("users"))
            .hint("SeqScan")
            .hint("IndexScan")
            .hint("HashJoin", "u")
            .hint("Leading", "u")
            .hint("Leading", hintGroup("u", "s", "t"))
            .hint("Leading", hintGroup("u", 1))
            .hint("Parallel", "users", "?")
            .hint("Parallel", "users", 2, "invalid")
            .hint("Parallel", "users", 2, "hard", "extra")
            .hint("Rows", "u", "s", "10")
            .hint("Set", "enable_hashjoin")
            .hint("SeqScan", "unquoted relation")
            .hint(statementHint(id("SeqScan", QuoteStyle.DOUBLE_QUOTE), "users"))
            .hint("Seq Scan", "users")
            .build();

        var result = validator.validate(query);

        var hintProblems = result.problems().stream().filter(problem -> "select.hint".equals(problem.clausePath())).toList();
        assertEquals(query.hints().size(), hintProblems.size(), result.problems().toString());
    }

    @Test
    void validate_checksVersionCapabilitiesForHintComments() {
        var query = select(col("id")).from(tbl("users")).hint("SeqScan", "users").build();
        var old = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(8, 4)));
        assertTrue(hasUnsupportedFeature(old.validate(query).problems(), "select.hint"));

        var context = new SchemaValidationContext(SCHEMA);
        new PostgresStatementHintValidationRule().validate(query, context);
        assertTrue(context.problems().isEmpty());
    }

    @Test
    void validate_reportsPostgresStatementHintsAsUnsupported() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(18, 0)));
        Query query = select(col("id"))
            .from(tbl("users"))
            .hint("FutureHint", "users")
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "select.hint".equals(p.clausePath())));
    }

    @Test
    void validate_reportsPostgresStatementHintsAsUnsupportedAcrossDmlStatements() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(18, 0)));
        var insertStatement = insert("users")
            .columns(id("id"))
            .values(rows(row(lit(1L))))
            .hint("MAX_EXECUTION_TIME", 1000)
            .build();
        var updateStatement = update("users")
            .set(id("name"), lit("alice"))
            .hint("MAX_EXECUTION_TIME", 1000)
            .build();
        var deleteStatement = delete("users")
            .hint("MAX_EXECUTION_TIME", 1000)
            .build();
        var mergeStatement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .whenMatchedDelete()
            .hint("MAX_EXECUTION_TIME", 1000)
            .build();

        var insertResult = validator.validate(insertStatement);
        var updateResult = validator.validate(updateStatement);
        var deleteResult = validator.validate(deleteStatement);
        var mergeResult = validator.validate(mergeStatement);

        assertTrue(insertResult.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "insert.hint".equals(p.clausePath())));
        assertTrue(updateResult.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "update.hint".equals(p.clausePath())));
        assertTrue(deleteResult.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "delete.hint".equals(p.clausePath())));
        assertTrue(mergeResult.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge.hint".equals(p.clausePath())));
    }

    @Test
    void validate_reportsPostgresTableHintsAsUnsupported() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(18, 0)));
        Query query = select(col("id"))
            .from(tbl("users").hint("NOLOCK"))
            .build();

        var result = validator.validate(query);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "table.hint".equals(p.clausePath())));
    }

    @Test
    void dialect_ofDefaultsToLatestSupportedVersion() {
        var dialect = PostgresValidationDialect.of();

        assertEquals(SqlDialectVersion.of(18, 0), dialect.version());
        assertEquals("postgresql", dialect.name());
        assertTrue(dialect.capabilities().supports(SqlFeature.CTE_MATERIALIZATION));
    }

    @Test
    void dialect_additionalRulesAndFunctionCatalogAreWired() {
        var dialect = PostgresValidationDialect.of(SqlDialectVersion.of(9, 0));

        var catalog = dialect.functionCatalog();
        var rules = dialect.additionalRules();

        assertNotNull(catalog);
        assertTrue(catalog.resolve("to_json").isPresent());
        assertFalse(catalog.resolve("to_jsonb").isPresent());
        assertEquals(16, rules.size());
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresSelectFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresSelectClauseConsistencyRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresDistinctOnValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresCteFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresMergeFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresStatementHintValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresTableHintValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PostgresFunctionOrderByValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("LockingClauseFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("SequenceValueFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("HierarchicalQueryFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PivotFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("PatternRecognitionFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("JsonTableFeatureValidationRule")));
        assertTrue(rules.stream().anyMatch(r -> r.getClass().getSimpleName().equals("TableAccessFeatureValidationRule")));
    }

    @Test
    void validate_reportsMergeUnsupportedBeforePostgres15() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(14, 0)));
        MergeStatement statement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .whenMatchedDelete()
            .build();

        var result = validator.validate(statement);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge".equals(p.clausePath())));
    }

    @Test
    void validate_acceptsMergeFromPostgres15() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(15, 0)));
        MergeStatement statement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .whenMatchedDelete(col("s", "name").eq(lit("closed")))
            .whenMatchedDoNothing(col("s", "id").gt(lit(0L)))
            .whenNotMatchedDoNothing()
            .whenNotMatchedInsert(col("s", "name").isNotNull(), java.util.List.of(id("id"), id("name")), row(col("s", "id"), col("s", "name")))
            .build();

        var result = validator.validate(statement);

        assertFalse(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge".equals(p.clausePath())));
    }

    @Test
    void validate_reportsMergeBySourceAndReturningBeforePostgres18() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(15, 0)));
        MergeStatement statement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .whenNotMatchedBySourceUpdate(col("users", "name").eq(lit("stale")), java.util.List.of(set("name", col("s", "name"))))
            .whenMatchedDelete()
            .result(col("id").toSelectItem())
            .build();

        var result = validator.validate(statement);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge.clause".equals(p.clausePath())));
        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge.result".equals(p.clausePath())));
    }

    @Test
    void validate_acceptsMergeBySourceAndReturningFromPostgres18() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(18, 0)));
        MergeStatement statement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .whenNotMatchedBySourceUpdate(col("users", "name").eq(lit("stale")), java.util.List.of(set("name", col("s", "name"))))
            .whenMatchedDelete()
            .result(col("id").toSelectItem())
            .build();

        var result = validator.validate(statement);

        assertFalse(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && ("merge.clause".equals(p.clausePath()) || "merge.result".equals(p.clausePath()))));
    }

    @Test
    void validate_reportsMergeTopAsUnsupported() {
        var validator = SchemaStatementValidator.of(SCHEMA, PostgresValidationDialect.of(SqlDialectVersion.of(15, 0)));
        MergeStatement statement = merge("users")
            .source(tbl("users").as("s"))
            .on(col("users", "id").eq(col("s", "id")))
            .top(top(5))
            .whenMatchedDelete()
            .build();

        var result = validator.validate(statement);

        assertTrue(result.problems().stream()
            .anyMatch(p -> p.code() == ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED
                && "merge.top".equals(p.clausePath())));
    }

    @Test
    void dialect_ofRejectsNullVersion() {
        assertThrows(NullPointerException.class, () -> PostgresValidationDialect.of(null));
    }
}

