package io.sqm.dsl;

import io.sqm.core.*;
import io.sqm.core.internal.CellInputs;

import java.util.*;

/**
 * Minimal, ergonomic, static-import friendly helpers to build the core model
 * without touching parsers. Keep names short and predictable.
 * <p>
 * Usage (static import io.sqm.dsl.DSL.*):
 * </p>
 */
public final class Dsl {
    /**
     * Defines a NULL object.
     */
    public final static Object NULL = null;

    private Dsl() {
    }

    /**
     * Creates a ModelColumn using the public MODEL API.
     *
     * @param expression input expression
     * @param name       resolved model-column name
     * @return ModelColumn value
     */
    public static ModelColumn modelColumn(Expression expression, Identifier name) {
        return ModelColumn.of(expression, name);
    }

    /**
     * Creates a CellRefExpr using the public MODEL API.
     *
     * @param model     optional model qualifier; {@code null} when absent
     * @param measure   measure name
     * @param selectors non-empty cell selectors
     * @return CellRefExpr value
     */
    public static CellRefExpr cellRefExpr(Identifier model, Identifier measure, List<CellSelector> selectors) {
        return CellRefExpr.of(model, measure, selectors);
    }

    /**
     * Starts a readable cell whose selectors can be added fluently.
     * @param model optional qualifier; {@code null} when absent
     * @param measure measure name
     * @return cell builder
     */
    public static CellRefExpr.Builder cellRefExpr(Identifier model, Identifier measure) {
        return CellRefExpr.builder().model(model).measure(measure);
    }

    /**
     * Starts a readable cell, e.g. {@code cellRef("sales").selector("Bike").selector(2026).build()}.
     * Use {@code .model("baseline")} to qualify a reference model.
     * @param measure measure name
     * @return cell builder
     */
    public static CellRefExpr.Builder cellRef(String measure) {
        return cellRef(id(measure));
    }

    /**
     * Starts a readable cell with a possibly quoted measure name.
     * @param measure measure name
     * @return cell builder
     */
    public static CellRefExpr.Builder cellRef(Identifier measure) {
        return cellRefExpr(null, measure);
    }

    /**
     * Starts a writable cell, e.g. {@code cellTarget("sales").address("Bike").address(2026).build()}.
     * @param measure writable measure name
     * @return cell builder
     */
    public static CellTarget.Builder cellTarget(String measure) {
        return cellTarget(id(measure));
    }

    /**
     * Starts a writable cell with a possibly quoted measure name.
     * @param measure writable measure name
     * @return cell builder
     */
    public static CellTarget.Builder cellTarget(Identifier measure) {
        return CellTarget.builder().measure(measure);
    }

    /**
     * Creates a CellTarget using the public MODEL API.
     *
     * @param measure   writable measure name
     * @param addresses non-empty cell addresses
     * @return CellTarget value
     */
    public static CellTarget cellTarget(Identifier measure, List<CellAddress> addresses) {
        return CellTarget.of(measure, addresses);
    }

    /**
     * Creates a ModelAggregateExpr using the public MODEL API.
     *
     * @param aggregate aggregate invocation
     * @param selectors non-empty cell selectors
     * @return ModelAggregateExpr value
     */
    public static ModelAggregateExpr modelAggregateExpr(FunctionExpr aggregate, List<CellSelector> selectors) {
        return ModelAggregateExpr.of(aggregate, selectors);
    }

    /**
     * Creates a CurrentDimensionExpr using the public MODEL API.
     *
     * @param dimension optional explicit dimension name; {@code null} when absent
     * @return CurrentDimensionExpr value
     */
    public static CurrentDimensionExpr currentDimensionExpr(Identifier dimension) {
        return CurrentDimensionExpr.of(dimension);
    }

    /**
     * Creates a IterationNumberExpr using the public MODEL API.
     *
     * @return IterationNumberExpr value
     */
    public static IterationNumberExpr iterationNumberExpr() {
        return IterationNumberExpr.of();
    }

    /**
     * Creates a PreviousModelValueExpr using the public MODEL API.
     *
     * @param cell cell from the previous iteration
     * @return PreviousModelValueExpr value
     */
    public static PreviousModelValueExpr previousModelValueExpr(CellRefExpr cell) {
        return PreviousModelValueExpr.of(cell);
    }

    /**
     * Creates a PresenceValueExpr using the public MODEL API.
     *
     * @param mode        presence test mode
     * @param cell        cell whose presence is tested
     * @param whenPresent value when present
     * @param whenAbsent  value when absent
     * @return PresenceValueExpr value
     */
    public static PresenceValueExpr presenceValueExpr(PresenceMode mode, CellRefExpr cell, Expression whenPresent, Expression whenAbsent) {
        return PresenceValueExpr.of(mode, cell, whenPresent, whenAbsent);
    }

    /**
     * Creates a CellPresentPredicate using the public MODEL API.
     *
     * @param cell cell whose input presence is tested
     * @return CellPresentPredicate value
     */
    public static CellPresentPredicate cellPresentPredicate(CellRefExpr cell) {
        return CellPresentPredicate.of(cell);
    }

    /**
     * Creates a IterationSpec using the public MODEL API.
     *
     * @param limit iteration limit
     * @param until optional termination condition; {@code null} when absent
     * @return IterationSpec value
     */
    public static IterationSpec iterationSpec(Expression limit, Predicate until) {
        return IterationSpec.of(limit, until);
    }

    /**
     * Creates an iteration specification without an UNTIL condition.
     *
     * @param limit iteration limit
     * @return iteration specification
     */
    public static IterationSpec iterationSpec(Expression limit) {
        return iterationSpec(limit, null);
    }

    /**
     * Creates a ModelRule using the public MODEL API.
     *
     * @param mode    optional override of the rule mode; {@code null} when absent
     * @param target  writable target
     * @param orderBy optional target evaluation order; {@code null} when absent
     * @param value   assigned expression
     * @return ModelRule value
     */
    public static ModelRule modelRule(RuleMode mode, CellTarget target, OrderBy orderBy, Expression value) {
        return ModelRule.of(mode, target, orderBy, value);
    }

    /**
     * Creates a ModelRules using the public MODEL API.
     *
     * @param defaultMode default assignment mode
     * @param order       rule evaluation order
     * @param iteration   optional iteration specification; {@code null} when absent
     * @param rules       non-empty rules
     * @return ModelRules value
     */
    public static ModelRules modelRules(RuleMode defaultMode, RuleOrder order, IterationSpec iteration, List<ModelRule> rules) {
        return ModelRules.of(defaultMode, order, iteration, rules);
    }

    /**
     * Creates a MainModel using the public MODEL API.
     *
     * @param name           optional main-model name; {@code null} when absent
     * @param partitions     partition declarations
     * @param dimensions     non-empty dimensions
     * @param measures       non-empty measures
     * @param navigationMode missing and null value behavior
     * @param uniquenessMode cell uniqueness policy
     * @param rules          model rules
     * @return MainModel value
     */
    public static MainModel mainModel(Identifier name, List<ModelColumn> partitions, List<ModelColumn> dimensions, List<ModelColumn> measures, NavigationMode navigationMode, UniquenessMode uniquenessMode, ModelRules rules) {
        return MainModel.of(name, partitions, dimensions, measures, navigationMode, uniquenessMode, rules);
    }

    /**
     * Creates a ReferenceModel using the public MODEL API.
     *
     * @param name           reference-model name
     * @param query          reference input query
     * @param dimensions     non-empty dimensions
     * @param measures       non-empty measures
     * @param navigationMode missing and null value behavior
     * @param uniquenessMode cell uniqueness policy
     * @return ReferenceModel value
     */
    public static ReferenceModel referenceModel(Identifier name, Query query, List<ModelColumn> dimensions, List<ModelColumn> measures, NavigationMode navigationMode, UniquenessMode uniquenessMode) {
        return ReferenceModel.of(name, query, dimensions, measures, navigationMode, uniquenessMode);
    }

    /**
     * Creates a ModelClause using the public MODEL API.
     *
     * @param returnRows result row selection
     * @param references read-only reference models
     * @param main       main model
     * @return ModelClause value
     */
    public static ModelClause modelClause(ReturnRows returnRows, List<ReferenceModel> references, MainModel main) {
        return ModelClause.of(returnRows, references, main);
    }

    /**
     * Creates a positional cell value, e.g. {@code cellValue("Bike")} or {@code cellValue(currentDimension())}.
     * Unlike implicit selector conversion, an explicitly wrapped predicate remains a value expression.
     *
     * @param value expression or literal value; {@code null} represents SQL NULL
     * @return CellSelector.Value value
     */
    public static CellSelector.Value cellValue(Object value) {
        return CellInputs.value(value);
    }

    /**
     * Wraps a complete predicate as a symbolic MODEL cell selector.
     *
     * @param predicate complete predicate, including its dimension operand
     * @return condition selector
     */
    public static CellSelector.Condition cellCondition(Predicate predicate) {
        return CellSelector.Condition.of(predicate);
    }

    /**
     * Creates a wildcard cell selector whose position determines its dimension.
     *
     * @return selector wrapping a bare ANY predicate
     */
    public static CellSelector.Condition cellAny() {
        return cellCondition(isAny());
    }

    /**
     * Creates bare ANY for a complete MODEL cell-selector condition.
     *
     * @return wildcard whose dimension is inferred from the selector position
     */
    public static IsAnyPredicate isAny() {
        return IsAnyPredicate.of(null);
    }

    /**
     * Creates a named MODEL wildcard, for example {@code product IS ANY}.
     *
     * @param dimension explicit dimension expression
     * @return wildcard predicate
     */
    public static IsAnyPredicate isAny(Expression dimension) {
        return IsAnyPredicate.of(Objects.requireNonNull(dimension, "dimension"));
    }

    /**
     * Creates a MODEL wildcard for an unqualified dimension column.
     *
     * @param dimension dimension column name
     * @return wildcard predicate
     */
    public static IsAnyPredicate isAny(String dimension) {
        return isAny(col(dimension));
    }

    /**
     * Creates a CellFor Values using the public MODEL API.
     *
     * @param dimensions non-empty dimension names
     * @param values non-empty explicit values or a query expression producing dimension tuples
     * @return CellFor.Values value
     */
    public static CellFor.Values cellForValues(List<Identifier> dimensions, ValueSet values) {
        return CellFor.Values.of(dimensions, values);
    }

    /**
     * Creates a FOR generator from a query whose columns supply the dimensions in order.
     *
     * @param dimensions non-empty dimension names
     * @param query      query producing dimension tuples
     * @return query-backed values generator
     */
    public static CellFor.Values cellForValues(List<Identifier> dimensions, Query query) {
        return cellForValues(dimensions, QueryExpr.of(Objects.requireNonNull(query, "query")));
    }

    /**
     * Creates a CellFor Range using the public MODEL API.
     *
     * @param dimension   dimension name
     * @param likePattern optional range template; {@code null} when absent
     * @param from        inclusive start
     * @param to          inclusive end
     * @param direction   range direction
     * @param step        positive range step
     * @return CellFor.Range value
     */
    public static CellFor.Range cellForRange(Identifier dimension, Expression likePattern, Expression from, Expression to, RangeDirection direction, Expression step) {
        return CellFor.Range.of(dimension, likePattern, from, to, direction, step);
    }

    /**
     * Creates a stepped FOR range without a LIKE template.
     * For example, {@code cellForRange("year", 2026, 2030, RangeDirection.INCREMENT, 2)}.
     *
     * @param dimension dimension name
     * @param from inclusive start, as a literal value or expression
     * @param to inclusive end, as a literal value or expression
     * @param direction range direction
     * @param step positive step, as a literal value or expression
     * @return range generator
     */
    public static CellFor.Range cellForRange(String dimension, Object from, Object to, RangeDirection direction, Object step) {
        return cellForRange(id(dimension), from, to, direction, step);
    }

    /**
     * Creates a stepped FOR range without a LIKE template, preserving dimension quoting.
     * @param dimension quote-aware dimension name
     * @param from inclusive start, as a literal value or expression
     * @param to inclusive end, as a literal value or expression
     * @param direction range direction
     * @param step positive step, as a literal value or expression
     * @return range generator
     */
    public static CellFor.Range cellForRange(Identifier dimension, Object from, Object to, RangeDirection direction, Object step) {
        return cellForRange(dimension, null,
            from instanceof Expression expression ? expression : lit(from),
            to instanceof Expression expression ? expression : lit(to), direction,
            step instanceof Expression expression ? expression : lit(step));
    }

    /**
     * Creates a ModelClause Builder using the public MODEL API.
     *
     * @return ModelClause.Builder value
     */
    public static ModelClause.Builder model() {
        return ModelClause.builder();
    }

    /**
     * Creates a MainModel Builder using the public MODEL API.
     *
     * @return MainModel.Builder value
     */
    public static MainModel.Builder mainModel() {
        return MainModel.builder();
    }

    /**
     * Creates a ReferenceModel Builder using the public MODEL API.
     *
     * @return ReferenceModel.Builder value
     */
    public static ReferenceModel.Builder referenceModel() {
        return ReferenceModel.builder();
    }

    /**
     * Creates a ModelRules Builder using the public MODEL API.
     *
     * @return ModelRules.Builder value
     */
    public static ModelRules.Builder modelRules() {
        return ModelRules.builder();
    }

    /**
     * Creates a ReferenceModel Builder using the public MODEL API.
     *
     * @param name  model name
     * @param query reference query
     * @return ReferenceModel.Builder value
     */
    public static ReferenceModel.Builder referenceModel(String name, Query query) {
        return ReferenceModel.builder().name(Identifier.of(name)).query(query);
    }

    /**
     * Creates a ModelColumn using the public MODEL API.
     *
     * @param column unqualified source column
     * @return ModelColumn value
     */
    public static ModelColumn modelColumn(String column) {
        return ModelColumn.of(col(column), id(column));
    }

    /**
     * Creates a ModelColumn using the public MODEL API.
     *
     * @param column source column
     * @param name   model name
     * @return ModelColumn value
     */
    public static ModelColumn modelColumn(String column, String name) {
        return ModelColumn.of(col(column), id(name));
    }

    /**
     * Creates a ModelColumn using the public MODEL API.
     *
     * @param column qualified or quoted source column
     * @return ModelColumn value
     */
    public static ModelColumn modelColumn(ColumnExpr column) {
        return ModelColumn.of(column, column.name());
    }

    /**
     * Creates a ModelColumn using the public MODEL API.
     *
     * @param expression source expression
     * @param name       model name
     * @return ModelColumn value
     */
    public static ModelColumn modelColumn(Expression expression, String name) {
        return ModelColumn.of(expression, id(name));
    }

    /**
     * Creates a CellRefExpr using the public MODEL API.
     *
     * @param measure   measure name
     * @param selectors selectors, expressions, or literal dimension values
     * @return CellRefExpr value
     */
    public static CellRefExpr cellRef(String measure, Object... selectors) {
        return CellRefExpr.of(null, id(measure), Arrays.stream(selectors)
            .map(CellInputs::selector).toList());
    }

    /**
     * Creates a CellRefExpr using the public MODEL API.
     *
     * @param model     model qualifier
     * @param measure   measure name
     * @param selectors typed cell selectors
     * @return CellRefExpr value
     */
    public static CellRefExpr cellRef(Identifier model, Identifier measure, CellSelector... selectors) {
        return CellRefExpr.of(Objects.requireNonNull(model, "model"), measure, List.of(selectors));
    }

    /**
     * Creates a CellTarget using the public MODEL API.
     *
     * @param measure   writable measure name
     * @param addresses addresses, expressions, or literal dimension values
     * @return CellTarget value
     */
    public static CellTarget cellTarget(String measure, Object... addresses) {
        return CellTarget.of(id(measure), Arrays.stream(addresses)
            .map(CellInputs::address).toList());
    }

    /**
     * Creates a ModelRule using the public MODEL API.
     *
     * @param target writable target
     * @param value  assigned expression
     * @return ModelRule value
     */
    public static ModelRule modelRule(CellTarget target, Expression value) {
        return ModelRule.of(null, target, null, value);
    }

    /**
     * Creates a CurrentDimensionExpr using the public MODEL API.
     *
     * @return CurrentDimensionExpr value
     */
    public static CurrentDimensionExpr currentDimension() {
        return CurrentDimensionExpr.of(null);
    }

    /**
     * Creates a CurrentDimensionExpr using the public MODEL API.
     *
     * @param dimension dimension name
     * @return CurrentDimensionExpr value
     */
    public static CurrentDimensionExpr currentDimension(String dimension) {
        return currentDimension(id(dimension));
    }

    /**
     * Creates an explicit CV expression with a quote-aware dimension name.
     * @param dimension dimension name
     * @return current dimension value expression
     */
    public static CurrentDimensionExpr currentDimension(Identifier dimension) {
        return CurrentDimensionExpr.of(Objects.requireNonNull(dimension, "dimension"));
    }

    /**
     * Creates a IterationNumberExpr using the public MODEL API.
     *
     * @return IterationNumberExpr value
     */
    public static IterationNumberExpr iterationNumber() {
        return IterationNumberExpr.of();
    }

    /**
     * Creates a PresenceValueExpr using the public MODEL API.
     *
     * @param cell        tested cell
     * @param whenPresent present branch
     * @param whenAbsent  absent branch
     * @return PresenceValueExpr value
     */
    public static PresenceValueExpr presenceValue(CellRefExpr cell, Expression whenPresent, Expression whenAbsent) {
        return PresenceValueExpr.of(PresenceMode.CELL, cell, whenPresent, whenAbsent);
    }

    /**
     * Creates a PresenceValueExpr using the public MODEL API.
     *
     * @param cell        tested cell
     * @param whenPresent present branch
     * @param whenAbsent  absent branch
     * @return PresenceValueExpr value
     */
    public static PresenceValueExpr presenceNonNullValue(CellRefExpr cell, Expression whenPresent, Expression whenAbsent) {
        return PresenceValueExpr.of(PresenceMode.NON_NULL_VALUE, cell, whenPresent, whenAbsent);
    }

    /**
     * Creates a CellPresentPredicate using the public MODEL API.
     *
     * @param cell tested cell
     * @return CellPresentPredicate value
     */
    public static CellPresentPredicate cellIsPresent(CellRefExpr cell) {
        return CellPresentPredicate.of(cell);
    }

    /**
     * Creates a CellFor Values using the public MODEL API.
     *
     * @param dimension dimension name
     * @param values    generated literal values or expressions
     * @return CellFor.Values value
     */
    public static CellFor.Values cellForValues(String dimension, Object... values) {
        return cellForValues(dimension, row(values));
    }

    /**
     * Creates a single-dimension FOR generator from an existing value set.
     *
     * @param dimension dimension name
     * @param values scalar list, one-column tuples, or query expression
     * @return values generator
     */
    public static CellFor.Values cellForValues(String dimension, ValueSet values) {
        return cellForValues(List.of(id(dimension)), values);
    }

    /**
     * Creates a single-dimension FOR generator from a query.
     *
     * @param dimension dimension name
     * @param query query producing dimension values
     * @return query-backed values generator
     */
    public static CellFor.Values cellForValues(String dimension, Query query) {
        return cellForValues(List.of(id(dimension)), query);
    }

    /**
     * Creates an ordered statement sequence from statements.
     *
     * @param statements statements in source order
     * @return immutable statement sequence
     */
    public static StatementSequence statementSequence(Statement... statements) {
        return StatementSequence.of(statements);
    }

    /**
     * Creates an ordered statement sequence from a statement list.
     *
     * @param statements statements in source order
     * @return immutable statement sequence
     */
    public static StatementSequence statementSequence(List<? extends Statement> statements) {
        return StatementSequence.of(statements);
    }

    /* ========================= Identifiers ========================= */

    /**
     * Creates an identifier helper value.
     *
     * @param value identifier text
     * @return quote-aware identifier with default quote style
     */
    public static Identifier id(String value) {
        return Identifier.of(value);
    }

    /**
     * Creates an identifier helper value with an explicit quote style.
     *
     * @param value      identifier text
     * @param quoteStyle identifier quote style
     * @return quote-aware identifier with requested quote style
     */
    public static Identifier id(String value, QuoteStyle quoteStyle) {
        return Identifier.of(value, quoteStyle);
    }

    /* ========================= QualifiedName ========================= */

    /**
     * Creates a qualified name from string parts using default quote style.
     *
     * @param parts identifier values in source order
     * @return a qualified name
     */
    public static QualifiedName qualify(String... parts) {
        return QualifiedName.of(parts);
    }

    /**
     * Creates a qualified name from identifier parts.
     *
     * @param parts identifier parts in source order
     * @return a qualified name
     */
    public static QualifiedName qualify(Identifier... parts) {
        return QualifiedName.of(parts);
    }

    /**
     * Creates a sequence value expression for the next sequence value.
     *
     * @param sequence sequence name, optionally qualified with dots
     * @return a sequence next-value expression
     */
    public static SequenceValueExpr nextValue(String sequence) {
        return nextValue(QualifiedName.of(sequence.split("\\.")));
    }

    /**
     * Creates a sequence value expression for the next sequence value.
     *
     * @param sequence sequence name
     * @return a sequence next-value expression
     */
    public static SequenceValueExpr nextValue(QualifiedName sequence) {
        return SequenceValueExpr.of(sequence, SequenceValueKind.NEXT_VALUE);
    }

    /**
     * Creates a sequence value expression for the current sequence value.
     *
     * @param sequence sequence name, optionally qualified with dots
     * @return a sequence current-value expression
     */
    public static SequenceValueExpr currentValue(String sequence) {
        return currentValue(QualifiedName.of(sequence.split("\\.")));
    }

    /**
     * Creates a sequence value expression for the current sequence value.
     *
     * @param sequence sequence name
     * @return a sequence current-value expression
     */
    public static SequenceValueExpr currentValue(QualifiedName sequence) {
        return SequenceValueExpr.of(sequence, SequenceValueKind.CURRENT_VALUE);
    }

    /**
     * Creates a {@code PRIOR} expression for hierarchical queries.
     *
     * @param expr expression evaluated against the parent row
     * @return prior expression
     */
    public static PriorExpr prior(Expression expr) {
        return PriorExpr.of(expr);
    }

    /**
     * Creates a hierarchical query clause.
     *
     * @param startWith       optional root-row predicate
     * @param connectBy       parent-child relationship predicate
     * @param noCycle         whether cycle-safe traversal is requested
     * @param orderSiblingsBy optional sibling ordering clause
     * @return hierarchical query clause
     */
    public static HierarchicalQueryClause hierarchy(Predicate startWith, Predicate connectBy, boolean noCycle, OrderBy orderSiblingsBy) {
        return HierarchicalQueryClause.of(startWith, connectBy, noCycle, orderSiblingsBy);
    }

    /**
     * Creates a hierarchical query clause without sibling ordering.
     *
     * @param startWith optional root-row predicate
     * @param connectBy parent-child relationship predicate
     * @param noCycle   whether cycle-safe traversal is requested
     * @return hierarchical query clause
     */
    public static HierarchicalQueryClause hierarchy(Predicate startWith, Predicate connectBy, boolean noCycle) {
        return hierarchy(startWith, connectBy, noCycle, null);
    }

    /* ========================= Tables ========================= */

    /**
     * Creates a table with the provided name.
     *
     * @param name a name of the table.
     * @return a table.
     */
    public static Table tbl(String name) {
        return tbl(null, name, null, Table.Inheritance.DEFAULT);
    }

    /**
     * Creates a table with the provided schema and name.
     *
     * @param schema a table schema.
     * @param name   a table name.
     * @return a table.
     */
    public static Table tbl(String schema, String name) {
        return tbl(schema, name, null, Table.Inheritance.DEFAULT);
    }

    /**
     * Creates a table with the provided quote-aware table name identifier.
     *
     * @param name table name identifier
     * @return a table
     */
    public static Table tbl(Identifier name) {
        return Table.of(name);
    }

    /**
     * Creates a table with the provided quote-aware schema and name identifiers.
     *
     * @param schema schema identifier
     * @param name   table name identifier
     * @return a table
     */
    public static Table tbl(Identifier schema, Identifier name) {
        return Table.of(schema, name, null, Table.Inheritance.DEFAULT);
    }

    /**
     * Creates a table with provided schema, name and alias.
     *
     * @param schema optional schema identifier
     * @param name   table name identifier (unqualified)
     * @param alias  optional table alias identifier
     * @return a newly created table instance
     */
    static Table tbl(String schema, String name, String alias) {
        return tbl(schema, name, alias, Table.Inheritance.DEFAULT);
    }

    /**
     * Creates a table with provided parameters.
     *
     * @param schema      optional schema identifier
     * @param name        table name identifier (unqualified)
     * @param alias       optional table alias identifier
     * @param inheritance inheritance behavior
     * @return a newly created table instance
     */
    static Table tbl(String schema, String name, String alias, Table.Inheritance inheritance) {
        return Table.of(
            schema == null ? null : Identifier.of(schema),
            Identifier.of(name),
            alias == null ? null : Identifier.of(alias),
            inheritance
        );
    }

    /**
     * Creates a table version selector for timestamp-based access.
     *
     * @param value timestamp expression
     * @return table version selector
     */
    public static TableVersionSpec asOfTimestamp(Expression value) {
        return TableVersionSpec.of(TableVersionSpec.TableVersionKind.AS_OF_TIMESTAMP, value);
    }

    /**
     * Creates a table version selector for SCN-based access.
     *
     * @param value SCN expression
     * @return table version selector
     */
    public static TableVersionSpec asOfScn(Expression value) {
        return TableVersionSpec.of(TableVersionSpec.TableVersionKind.AS_OF_SCN, value);
    }

    /**
     * Creates a table version selector for a half-open version interval.
     *
     * @param start start version expression
     * @param end   end version expression
     * @return table version selector
     */
    public static TableVersionSpec tableVersionFromTo(Expression start, Expression end) {
        return TableVersionSpec.range(TableVersionSpec.TableVersionKind.FROM_TO, start, end);
    }

    /**
     * Creates a table version selector for an inclusive version interval.
     *
     * @param start start version expression
     * @param end   end version expression
     * @return table version selector
     */
    public static TableVersionSpec tableVersionBetween(Expression start, Expression end) {
        return TableVersionSpec.range(TableVersionSpec.TableVersionKind.BETWEEN, start, end);
    }

    /**
     * Creates a table version selector for rows contained in a version interval.
     *
     * @param start start version expression
     * @param end   end version expression
     * @return table version selector
     */
    public static TableVersionSpec tableVersionContainedIn(Expression start, Expression end) {
        return TableVersionSpec.range(TableVersionSpec.TableVersionKind.CONTAINED_IN, start, end);
    }

    /**
     * Creates a table version selector for all available row versions.
     *
     * @return table version selector
     */
    public static TableVersionSpec tableVersionAll() {
        return TableVersionSpec.all();
    }

    /**
     * Creates a table partition specification.
     *
     * @param names partition names
     * @return table partition specification
     */
    public static TablePartitionSpec tablePartition(String... names) {
        return TablePartitionSpec.partition(java.util.Arrays.stream(names).map(Identifier::of).toList());
    }

    /**
     * Creates a table subpartition specification.
     *
     * @param names subpartition names
     * @return table subpartition specification
     */
    public static TablePartitionSpec subpartition(String... names) {
        return TablePartitionSpec.subpartition(java.util.Arrays.stream(names).map(Identifier::of).toList());
    }

    /**
     * Creates a table sample specification.
     *
     * @param method         sampling method
     * @param unit           sampling unit
     * @param amount         sample amount expression
     * @param repeatableSeed optional repeatable seed expression
     * @return table sample
     */
    public static TableSampleSpec tableSample(TableSampleSpec.SampleMethod method, TableSampleSpec.SampleUnit unit, Expression amount, Expression repeatableSeed) {
        return TableSampleSpec.of(method, unit, amount, repeatableSeed);
    }

    /**
     * Creates a sampled table.
     *
     * @param source source table reference
     * @param sample table sample
     * @return sampled table
     */
    public static SampledTable sampled(TableRef source, TableSampleSpec sample) {
        return SampledTable.of(source, sample);
    }

    /**
     * Starts construction of a pattern-recognition relation.
     *
     * @param source source relation
     * @return pattern-recognition builder initialized with the source
     */
    public static PatternRecognitionTable.Builder matchRecognize(TableRef source) {
        return PatternRecognitionTable.builder().source(source);
    }

    /**
     * Creates a pattern measure with a string alias.
     *
     * @param expression measure expression
     * @param alias      required output alias
     * @return pattern measure
     */
    public static PatternMeasure patternMeasure(Expression expression, String alias) {
        return PatternMeasure.of(expression, Identifier.of(alias));
    }

    /**
     * Creates a pattern measure with a quote-aware alias.
     *
     * @param expression measure expression
     * @param alias      required output alias
     * @return pattern measure
     */
    public static PatternMeasure patternMeasure(Expression expression, Identifier alias) {
        return PatternMeasure.of(expression, alias);
    }

    /**
     * Creates a pattern-variable definition.
     *
     * @param variable  primary variable name
     * @param condition variable condition
     * @return pattern definition
     */
    public static PatternDefinition patternDefinition(String variable, Predicate condition) {
        return PatternDefinition.of(Identifier.of(variable), condition);
    }

    /**
     * Creates a pattern-variable definition using a quote-aware identifier.
     *
     * @param variable  primary variable name
     * @param condition variable condition
     * @return pattern definition
     */
    public static PatternDefinition patternDefinition(Identifier variable, Predicate condition) {
        return PatternDefinition.of(variable, condition);
    }

    /**
     * Creates a named subset using string identifiers.
     *
     * @param name      subset name
     * @param variables primary variables included in the subset
     * @return pattern subset
     */
    public static PatternSubset patternSubset(String name, String... variables) {
        return PatternSubset.of(
            Identifier.of(name),
            Arrays.stream(variables).map(Identifier::of).toList()
        );
    }

    /**
     * Creates a named subset using quote-aware identifiers.
     *
     * @param name      subset name
     * @param variables primary variables included in the subset
     * @return pattern subset
     */
    public static PatternSubset patternSubset(Identifier name, Identifier... variables) {
        return PatternSubset.of(name, List.of(variables));
    }

    /**
     * Creates a primary pattern-variable occurrence.
     *
     * @param name variable name
     * @return variable pattern
     */
    public static MatchPattern.Variable patternVar(String name) {
        return patternVar(Identifier.of(name));
    }

    /**
     * Creates a primary pattern-variable occurrence.
     *
     * @param name quote-aware variable name
     * @return variable pattern
     */
    public static MatchPattern.Variable patternVar(Identifier name) {
        return MatchPattern.Variable.of(name);
    }

    /**
     * Creates a pattern-variable column expression.
     *
     * @param variable pattern variable
     * @param column   input-column name
     * @return pattern column expression
     */
    public static PatternColumnExpr patternColumn(String variable, String column) {
        return patternColumn(Identifier.of(variable), Identifier.of(column));
    }

    /**
     * Creates a pattern-variable column expression.
     *
     * @param variable quote-aware pattern variable
     * @param column   quote-aware input-column name
     * @return pattern column expression
     */
    public static PatternColumnExpr patternColumn(Identifier variable, Identifier column) {
        return PatternColumnExpr.of(variable, column);
    }

    /**
     * Creates an ordered sequence, collapsing a single element to that element.
     *
     * @param patterns ordered pattern elements
     * @return sequence or the single supplied element
     */
    public static MatchPattern patternSequence(MatchPattern... patterns) {
        if (patterns.length == 1) {
            return Objects.requireNonNull(patterns[0], "patterns[0]");
        }
        return MatchPattern.Sequence.of(List.of(patterns));
    }

    /**
     * Creates an ordered alternation.
     *
     * @param patterns ordered alternatives
     * @return pattern alternation
     */
    public static MatchPattern.Alternation patternAlternation(MatchPattern... patterns) {
        return MatchPattern.Alternation.of(List.of(patterns));
    }

    /**
     * Creates a pattern permutation.
     *
     * @param patterns elements to match in any order
     * @return pattern permutation
     */
    public static MatchPattern.Permutation patternPermute(MatchPattern... patterns) {
        return MatchPattern.Permutation.of(List.of(patterns));
    }

    /**
     * Creates the partition-start anchor.
     *
     * @return start anchor
     */
    public static MatchPattern.Anchor patternStart() {
        return MatchPattern.Anchor.of(MatchPattern.Anchor.Kind.START);
    }

    /**
     * Creates the partition-end anchor.
     *
     * @return end anchor
     */
    public static MatchPattern.Anchor patternEnd() {
        return MatchPattern.Anchor.of(MatchPattern.Anchor.Kind.END);
    }

    /**
     * Returns the empty match pattern.
     *
     * @return empty pattern
     */
    public static MatchPattern.Empty emptyPattern() {
        return MatchPattern.empty();
    }

    /**
     * Excludes rows matched by a child pattern from all-rows output.
     *
     * @param pattern child pattern
     * @return exclusion pattern
     */
    public static MatchPattern.Exclusion excludePattern(MatchPattern pattern) {
        return MatchPattern.Exclusion.of(pattern);
    }

    /**
     * Repeats a pattern zero or more times greedily.
     *
     * @param pattern child pattern
     * @return quantified pattern
     */
    public static MatchPattern.Quantified zeroOrMore(MatchPattern pattern) {
        return repeatPattern(pattern, 0, null, false);
    }

    /**
     * Repeats a pattern one or more times greedily.
     *
     * @param pattern child pattern
     * @return quantified pattern
     */
    public static MatchPattern.Quantified oneOrMore(MatchPattern pattern) {
        return repeatPattern(pattern, 1, null, false);
    }

    /**
     * Makes a pattern optional using a greedy quantifier.
     *
     * @param pattern child pattern
     * @return quantified pattern
     */
    public static MatchPattern.Quantified optionalPattern(MatchPattern pattern) {
        return repeatPattern(pattern, 0, 1, false);
    }

    /**
     * Creates a bounded or unbounded pattern quantifier.
     *
     * @param pattern   child pattern
     * @param minimum   non-negative minimum repetition count
     * @param maximum   maximum repetition count, or {@code null} when unbounded
     * @param reluctant whether matching is reluctant
     * @return quantified pattern
     */
    public static MatchPattern.Quantified repeatPattern(
        MatchPattern pattern,
        Integer minimum,
        Integer maximum,
        boolean reluctant
    ) {
        return MatchPattern.Quantified.of(pattern, minimum, maximum, reluctant);
    }

    /**
     * Selects one output row per match.
     *
     * @return rows-per-match specification
     */
    public static RowsPerMatch oneRowPerMatch() {
        return RowsPerMatch.of(RowsPerMatch.Mode.ONE, RowsPerMatch.EmptyMatchHandling.DEFAULT);
    }

    /**
     * Selects all output rows per match with default empty-match handling.
     *
     * @return rows-per-match specification
     */
    public static RowsPerMatch allRowsPerMatch() {
        return allRowsPerMatch(RowsPerMatch.EmptyMatchHandling.DEFAULT);
    }

    /**
     * Selects all output rows per match with explicit empty-match handling.
     *
     * @param emptyMatchHandling empty/unmatched-row behavior
     * @return rows-per-match specification
     */
    public static RowsPerMatch allRowsPerMatch(RowsPerMatch.EmptyMatchHandling emptyMatchHandling) {
        return RowsPerMatch.of(RowsPerMatch.Mode.ALL, emptyMatchHandling);
    }

    /**
     * Resumes after the last row of an accepted match.
     *
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipPastLastRow() {
        return AfterMatchSkip.of(AfterMatchSkip.Kind.PAST_LAST_ROW, AfterMatchSkip.Position.DEFAULT, null);
    }

    /**
     * Resumes at the next row after the match start.
     *
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToNextRow() {
        return AfterMatchSkip.of(AfterMatchSkip.Kind.TO_NEXT_ROW, AfterMatchSkip.Position.DEFAULT, null);
    }

    /**
     * Resumes at a named pattern variable's default occurrence.
     *
     * @param variable target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToPattern(String variable) {
        return skipToPattern(Identifier.of(variable));
    }

    /**
     * Resumes at a named pattern variable's default occurrence.
     *
     * @param variable quote-aware target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToPattern(Identifier variable) {
        return AfterMatchSkip.of(AfterMatchSkip.Kind.TO_VARIABLE, AfterMatchSkip.Position.DEFAULT, variable);
    }

    /**
     * Resumes at the first occurrence of a named pattern variable.
     *
     * @param variable target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToFirst(String variable) {
        return skipToFirst(Identifier.of(variable));
    }

    /**
     * Resumes at the first occurrence of a named pattern variable.
     *
     * @param variable quote-aware target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToFirst(Identifier variable) {
        return AfterMatchSkip.of(AfterMatchSkip.Kind.TO_VARIABLE, AfterMatchSkip.Position.FIRST, variable);
    }

    /**
     * Resumes at the last occurrence of a named pattern variable.
     *
     * @param variable target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToLast(String variable) {
        return skipToLast(Identifier.of(variable));
    }

    /**
     * Resumes at the last occurrence of a named pattern variable.
     *
     * @param variable quote-aware target variable
     * @return after-match skip specification
     */
    public static AfterMatchSkip skipToLast(Identifier variable) {
        return AfterMatchSkip.of(AfterMatchSkip.Kind.TO_VARIABLE, AfterMatchSkip.Position.LAST, variable);
    }

    /**
     * Creates an argument-free classifier expression.
     *
     * @return classifier expression
     */
    public static ClassifierExpr classifier() {
        return ClassifierExpr.of(null);
    }

    /**
     * Creates a classifier expression for a string variable.
     *
     * @param variable pattern variable
     * @return classifier expression
     */
    public static ClassifierExpr classifier(String variable) {
        return classifier(Identifier.of(variable));
    }

    /**
     * Creates a classifier expression for a quote-aware variable.
     *
     * @param variable pattern variable
     * @return classifier expression
     */
    public static ClassifierExpr classifier(Identifier variable) {
        return ClassifierExpr.of(variable);
    }

    /**
     * Returns the match ordinal within the current partition.
     *
     * @return match-number expression
     */
    public static MatchNumberExpr matchNumber() {
        return MatchNumberExpr.of();
    }

    /**
     * Navigates to the first row for the wrapped expression.
     *
     * @param expression expression to evaluate
     * @return navigation expression
     */
    public static PatternNavigationExpr first(Expression expression) {
        return first(expression, null);
    }

    /**
     * Navigates to the first row using an explicit offset expression.
     *
     * @param expression expression to evaluate
     * @param offset     offset expression
     * @return navigation expression
     */
    public static PatternNavigationExpr first(Expression expression, Expression offset) {
        return PatternNavigationExpr.of(PatternNavigationExpr.Kind.FIRST, expression, offset);
    }

    /**
     * Navigates to the first row using an integer offset.
     *
     * @param expression expression to evaluate
     * @param offset     non-negative offset
     * @return navigation expression
     */
    public static PatternNavigationExpr first(Expression expression, int offset) {
        return first(expression, lit(offset));
    }

    /**
     * Navigates to the last row for the wrapped expression.
     *
     * @param expression expression to evaluate
     * @return navigation expression
     */
    public static PatternNavigationExpr last(Expression expression) {
        return last(expression, null);
    }

    /**
     * Navigates to the last row using an explicit offset expression.
     *
     * @param expression expression to evaluate
     * @param offset     offset expression
     * @return navigation expression
     */
    public static PatternNavigationExpr last(Expression expression, Expression offset) {
        return PatternNavigationExpr.of(PatternNavigationExpr.Kind.LAST, expression, offset);
    }

    /**
     * Navigates to the last row using an integer offset.
     *
     * @param expression expression to evaluate
     * @param offset     non-negative offset
     * @return navigation expression
     */
    public static PatternNavigationExpr last(Expression expression, int offset) {
        return last(expression, lit(offset));
    }

    /**
     * Navigates to the previous row for the wrapped expression.
     *
     * @param expression expression to evaluate
     * @return navigation expression
     */
    public static PatternNavigationExpr prev(Expression expression) {
        return prev(expression, null);
    }

    /**
     * Navigates to the previous row using an explicit offset expression.
     *
     * @param expression expression to evaluate
     * @param offset     offset expression
     * @return navigation expression
     */
    public static PatternNavigationExpr prev(Expression expression, Expression offset) {
        return PatternNavigationExpr.of(PatternNavigationExpr.Kind.PREV, expression, offset);
    }

    /**
     * Navigates to the previous row using an integer offset.
     *
     * @param expression expression to evaluate
     * @param offset     non-negative offset
     * @return navigation expression
     */
    public static PatternNavigationExpr prev(Expression expression, int offset) {
        return prev(expression, lit(offset));
    }

    /**
     * Navigates to the next row for the wrapped expression.
     *
     * @param expression expression to evaluate
     * @return navigation expression
     */
    public static PatternNavigationExpr next(Expression expression) {
        return next(expression, null);
    }

    /**
     * Navigates to the next row using an explicit offset expression.
     *
     * @param expression expression to evaluate
     * @param offset     offset expression
     * @return navigation expression
     */
    public static PatternNavigationExpr next(Expression expression, Expression offset) {
        return PatternNavigationExpr.of(PatternNavigationExpr.Kind.NEXT, expression, offset);
    }

    /**
     * Navigates to the next row using an integer offset.
     *
     * @param expression expression to evaluate
     * @param offset     non-negative offset
     * @return navigation expression
     */
    public static PatternNavigationExpr next(Expression expression, int offset) {
        return next(expression, lit(offset));
    }

    /**
     * Applies running-match evaluation semantics.
     *
     * @param expression expression to evaluate
     * @return running evaluation expression
     */
    public static PatternEvaluationExpr running(Expression expression) {
        return PatternEvaluationExpr.of(PatternEvaluationExpr.Mode.RUNNING, expression);
    }

    /**
     * Applies completed-match evaluation semantics.
     *
     * @param expression expression to evaluate
     * @return final evaluation expression
     */
    public static PatternEvaluationExpr finalValue(Expression expression) {
        return PatternEvaluationExpr.of(PatternEvaluationExpr.Mode.FINAL, expression);
    }

    /**
     * Wraps a query as a table for use in FROM statement.
     *
     * @param query a query to wrap.
     * @return a table that wraps a query.
     */
    public static QueryTable tbl(Query query) {
        return TableRef.query(query);
    }

    /**
     * Wraps a list of rows expressions as a table for use in FROM statement.
     *
     * @param expr a list of rows expressions to wrap.
     * @return a table that wraps a list of rows expressions.
     */
    public static ValuesTable tbl(RowListExpr expr) {
        return TableRef.values(expr);
    }

    /**
     * Wraps a function expression as a table for use in FROM statement.
     *
     * @param expr a function expression to wrap.
     * @return a table that wraps a function expression.
     */
    public static FunctionTable tbl(FunctionExpr expr) {
        return TableRef.function(expr);
    }

    /**
     * Creates a JSON path specification.
     *
     * @param text JSON path text without SQL string literal delimiters
     * @return JSON path specification
     */
    public static JsonPathSpec jsonPath(String text) {
        return JsonPathSpec.of(text);
    }

    /**
     * Creates a JSON table reference.
     *
     * @param json     JSON context expression
     * @param rootPath row-pattern JSON path
     * @param columns  output columns
     * @return JSON table reference
     */
    public static JsonTable jsonTable(Expression json, JsonPathSpec rootPath, JsonTableColumn... columns) {
        return JsonTable.of(json, rootPath, List.of(columns));
    }

    /**
     * Creates a scalar JSON table column with dialect-default behavior.
     *
     * @param name column name
     * @param type SQL result type
     * @param path JSON path
     * @return scalar JSON table column
     */
    public static JsonTableScalarColumn jsonScalar(String name, TypeName type, JsonPathSpec path) {
        return JsonTableScalarColumn.of(Identifier.of(name), type, path);
    }

    /**
     * Creates a scalar JSON table column.
     *
     * @param name    column name
     * @param type    SQL result type
     * @param path    JSON path
     * @param wrapper wrapper behavior
     * @param onEmpty empty-result behavior
     * @param onError error behavior
     * @return scalar JSON table column
     */
    public static JsonTableScalarColumn jsonScalar(
        Identifier name,
        TypeName type,
        JsonPathSpec path,
        JsonTableScalarColumn.Wrapper wrapper,
        JsonTableBehavior onEmpty,
        JsonTableBehavior onError
    ) {
        return JsonTableScalarColumn.of(name, type, path, wrapper, onEmpty, onError);
    }

    /**
     * Creates an ordinality JSON table column.
     *
     * @param name column name
     * @return ordinality JSON table column
     */
    public static JsonTableOrdinalityColumn jsonOrdinality(String name) {
        return JsonTableOrdinalityColumn.of(Identifier.of(name));
    }

    /**
     * Creates an existence-test JSON table column with dialect-default behavior.
     *
     * @param name column name
     * @param type SQL result type
     * @param path JSON path
     * @return existence-test JSON table column
     */
    public static JsonTableExistsColumn jsonExists(String name, TypeName type, JsonPathSpec path) {
        return JsonTableExistsColumn.of(Identifier.of(name), type, path);
    }

    /**
     * Creates an existence-test JSON table column.
     *
     * @param name    column name
     * @param type    SQL result type
     * @param path    JSON path
     * @param onError error behavior
     * @return existence-test JSON table column
     */
    public static JsonTableExistsColumn jsonExists(Identifier name, TypeName type, JsonPathSpec path, JsonTableBehavior onError) {
        return JsonTableExistsColumn.of(name, type, path, onError);
    }

    /**
     * Creates a nested-path JSON table column group.
     *
     * @param path    nested JSON path
     * @param columns nested output columns
     * @return nested-path JSON table column group
     */
    public static JsonTableNestedPathColumn jsonNested(JsonPathSpec path, JsonTableColumn... columns) {
        return JsonTableNestedPathColumn.of(path, List.of(columns));
    }

    /**
     * Creates a JSON table empty/error behavior without a default expression.
     *
     * @param kind behavior kind
     * @return JSON table behavior
     */
    public static JsonTableBehavior jsonBehavior(JsonTableBehavior.Kind kind) {
        return JsonTableBehavior.of(kind);
    }

    /**
     * Creates a JSON table empty/error behavior.
     *
     * @param kind              behavior kind
     * @param defaultExpression expression used by {@link JsonTableBehavior.Kind#DEFAULT}
     * @return JSON table behavior
     */
    public static JsonTableBehavior jsonBehavior(JsonTableBehavior.Kind kind, Expression defaultExpression) {
        return JsonTableBehavior.of(kind, defaultExpression);
    }

    /**
     * Creates a table hint with the provided hint name.
     *
     * @param name hint name
     * @return a typed table hint
     */
    public static TableHint tableHint(String name) {
        return TableHint.of(name);
    }

    /**
     * Creates a table hint with the provided quote-aware hint name.
     *
     * @param name hint name
     * @return a typed table hint
     */
    public static TableHint tableHint(Identifier name) {
        return TableHint.of(name, List.of());
    }

    /**
     * Creates a table hint with the provided hint name and arguments.
     *
     * @param name hint name
     * @param args hint arguments
     * @return a typed table hint
     */
    public static TableHint tableHint(String name, Object... args) {
        return TableHint.of(name, args);
    }

    /**
     * Creates a table hint with the provided quote-aware hint name and arguments.
     *
     * @param name hint name
     * @param args hint arguments
     * @return a typed table hint
     */
    public static TableHint tableHint(Identifier name, Object... args) {
        return TableHint.of(name, args);
    }

    /**
     * Creates a statement hint with the provided hint name.
     *
     * @param name hint name
     * @return a typed statement hint
     */
    public static StatementHint statementHint(String name) {
        return StatementHint.of(name);
    }

    /**
     * Creates a statement hint with the provided quote-aware hint name.
     *
     * @param name hint name
     * @return a typed statement hint
     */
    public static StatementHint statementHint(Identifier name) {
        return StatementHint.of(name, List.of());
    }

    /**
     * Creates a statement hint with the provided hint name and arguments.
     *
     * @param name hint name
     * @param args convenience hint arguments
     * @return a typed statement hint
     */
    public static StatementHint statementHint(String name, Object... args) {
        return StatementHint.of(name, args);
    }

    /**
     * Creates a statement hint with the provided quote-aware hint name and arguments.
     *
     * @param name hint name
     * @param args convenience hint arguments
     * @return a typed statement hint
     */
    public static StatementHint statementHint(Identifier name, Object... args) {
        return StatementHint.of(name, args);
    }

    /**
     * Groups hint arguments, for example to describe an ordered pair of relations.
     *
     * @param args ordered hint arguments
     * @return the grouped hint argument
     */
    public static GroupedHintArg hintGroup(Object... args) {
        return GroupedHintArg.of(HintArg.fromAll(args));
    }

    /**
     * Creates a SQL Server table-variable reference.
     *
     * @param name canonical variable name with or without leading {@code @}
     * @return SQL Server table-variable reference
     */
    public static VariableTable tableVar(String name) {
        return tableVar(Identifier.of(stripTableVariableSigil(name)));
    }

    /**
     * Creates a SQL Server table-variable reference.
     *
     * @param name canonical variable identifier without leading {@code @}
     * @return SQL Server table-variable reference
     */
    public static VariableTable tableVar(Identifier name) {
        return TableRef.tableVariable(name);
    }

    /**
     * Creates a pivot measure.
     *
     * @param aggregateFunction aggregate function used by the pivot
     * @return pivot measure
     */
    public static PivotMeasure pivotMeasure(FunctionExpr aggregateFunction) {
        return PivotMeasure.of(aggregateFunction, null);
    }

    /**
     * Creates a pivot measure with an alias.
     *
     * @param aggregateFunction aggregate function used by the pivot
     * @param alias             measure alias
     * @return pivot measure
     */
    public static PivotMeasure pivotMeasure(FunctionExpr aggregateFunction, String alias) {
        return PivotMeasure.of(aggregateFunction, Identifier.of(alias));
    }

    /**
     * Creates a pivot value.
     *
     * @param value source value that maps to a pivot output column
     * @return pivot value
     */
    public static PivotValue pivotValue(Expression value) {
        return PivotValue.of(value, null);
    }

    /**
     * Creates a pivot value with an alias.
     *
     * @param value source value that maps to a pivot output column
     * @param alias output alias
     * @return pivot value
     */
    public static PivotValue pivotValue(Expression value, String alias) {
        return PivotValue.of(value, Identifier.of(alias));
    }

    /**
     * Creates a pivot table transform.
     *
     * @param source        source relation to pivot
     * @param measures      aggregate measures to produce
     * @param forExpression expression whose values become output columns
     * @param values        explicit pivot values
     * @return pivot table reference
     */
    public static PivotTable pivot(TableRef source, List<PivotMeasure> measures, Expression forExpression, PivotValue... values) {
        return PivotTable.of(source, measures, forExpression, List.of(values));
    }

    /**
     * Creates an unpivot input.
     *
     * @param sourceColumn source column read for this input branch
     * @param label        label emitted into the unpivot name column
     * @return unpivot input
     */
    public static UnpivotInput unpivotInput(String sourceColumn, Expression label) {
        return UnpivotInput.of(Identifier.of(sourceColumn), label);
    }

    /**
     * Creates an unpivot input.
     *
     * @param sourceColumns source columns read for this input branch
     * @param label         label emitted into the unpivot name column
     * @return unpivot input
     */
    public static UnpivotInput unpivotInput(List<Identifier> sourceColumns, Expression label) {
        return UnpivotInput.of(sourceColumns, label);
    }

    /**
     * Creates an unpivot table transform using dialect-default null handling.
     *
     * @param source      source relation to unpivot
     * @param valueColumn output value column
     * @param nameColumn  output name column
     * @param inputs      input column groups and labels
     * @return unpivot table reference
     */
    public static UnpivotTable unpivot(TableRef source, String valueColumn, String nameColumn, UnpivotInput... inputs) {
        return UnpivotTable.of(
            source,
            List.of(Identifier.of(valueColumn)),
            Identifier.of(nameColumn),
            List.of(inputs),
            UnpivotTable.NullTreatment.DIALECT_DEFAULT
        );
    }

    /* ========================= Columns ========================= */

    /**
     * Creates a column with the provided name.
     *
     * @param name a column name.
     * @return a column.
     */
    public static ColumnExpr col(String name) {
        return ColumnExpr.of(null, Identifier.of(name));
    }

    /**
     * Creates a column with the provided table and name.
     *
     * @param table a column table.
     * @param name  a column name.
     * @return a column.
     */
    public static ColumnExpr col(String table, String name) {
        return ColumnExpr.of(
            table == null ? null : Identifier.of(table),
            Identifier.of(name)
        );
    }

    /**
     * Creates a column with the provided quote-aware column name identifier.
     *
     * @param name column name identifier
     * @return a column
     */
    public static ColumnExpr col(Identifier name) {
        return ColumnExpr.of(null, name);
    }

    /**
     * Creates a column with the provided quote-aware table alias and column name identifiers.
     *
     * @param table table alias identifier
     * @param name  column name identifier
     * @return a column
     */
    public static ColumnExpr col(Identifier table, Identifier name) {
        return ColumnExpr.of(table, name);
    }

    /**
     * Creates an {@code inserted.<column>} SQL Server result expression.
     *
     * @param column result column name
     * @return result column expression
     */
    public static OutputColumnExpr inserted(String column) {
        return OutputColumnExpr.inserted(Identifier.of(column));
    }

    /**
     * Creates an {@code inserted.<column>} SQL Server result expression.
     *
     * @param column quote-aware result column identifier
     * @return result column expression
     */
    public static OutputColumnExpr inserted(Identifier column) {
        return OutputColumnExpr.inserted(column);
    }

    /**
     * Creates a {@code deleted.<column>} SQL Server result expression.
     *
     * @param column result column name
     * @return result column expression
     */
    public static OutputColumnExpr deleted(String column) {
        return OutputColumnExpr.deleted(Identifier.of(column));
    }

    /**
     * Creates a {@code deleted.<column>} SQL Server result expression.
     *
     * @param column quote-aware result column identifier
     * @return result column expression
     */
    public static OutputColumnExpr deleted(Identifier column) {
        return OutputColumnExpr.deleted(column);
    }

    /**
     * Creates an {@code inserted.*} SQL Server result item.
     *
     * @return output-star result item
     */
    public static OutputStarResultItem insertedAll() {
        return OutputStarResultItem.inserted();
    }

    /**
     * Creates a {@code deleted.*} SQL Server result item.
     *
     * @return output-star result item
     */
    public static OutputStarResultItem deletedAll() {
        return OutputStarResultItem.deleted();
    }

    /* ========================= Select Items ====================== */

    /**
     * Crates a '*' item for SELECT statement.
     *
     * @return select item.
     */
    public static StarSelectItem star() {
        return StarSelectItem.of();
    }

    /**
     * Crates a qualified '*' item for SELECT statement: t.*
     *
     * @param qualifier a star qualifier.
     * @return select item.
     */
    public static QualifiedStarSelectItem star(String qualifier) {
        return QualifiedStarSelectItem.of(Identifier.of(qualifier));
    }

    /**
     * Creates a qualified '*' item for SELECT statement with a quote-aware qualifier: t.*
     *
     * @param qualifier quote-aware qualifier identifier
     * @return select item
     */
    public static QualifiedStarSelectItem star(Identifier qualifier) {
        return QualifiedStarSelectItem.of(qualifier);
    }

    /**
     * Creates a {@code OUTPUT INTO} target without explicit target columns.
     *
     * @param target target relation
     * @return relation result target
     */
    public static RelationResultTarget resultRelationTarget(TableRef target) {
        return RelationResultTarget.of(target);
    }

    /**
     * Creates a {@code OUTPUT INTO} target with explicit target columns.
     *
     * @param target  target relation
     * @param columns target columns
     * @return relation result target
     */
    public static RelationResultTarget resultRelationTarget(TableRef target, Identifier... columns) {
        return RelationResultTarget.of(target, List.of(columns));
    }

    /**
     * Creates a {@code OUTPUT INTO} target with explicit target columns.
     *
     * @param target  target relation
     * @param columns target column names
     * @return relation result target
     */
    public static RelationResultTarget resultRelationTarget(TableRef target, String... columns) {
        return resultRelationTarget(target, java.util.Arrays.stream(columns).map(Identifier::of).toArray(Identifier[]::new));
    }

    /**
     * Creates a {@code OUTPUT INTO} target with explicit target columns.
     *
     * @param target  target table
     * @param columns target column names
     * @return relation result target
     */
    public static RelationResultTarget resultRelationTarget(String target, String... columns) {
        return resultRelationTarget(tbl(target), java.util.Arrays.stream(columns).map(Identifier::of).toArray(Identifier[]::new));
    }

    /**
     * Creates a {@code RETURNING ... INTO} variable target.
     *
     * @param variables target bind variables
     * @return variable result target
     */
    public static VariableResultTarget resultVariableTarget(ParamExpr... variables) {
        return VariableResultTarget.of(List.of(variables));
    }

    /**
     * Creates a {@code RETURNING ... INTO} variable target from parameter names.
     *
     * @param variables target bind variable names
     * @return variable result target
     */
    public static VariableResultTarget resultVariableTarget(String... variables) {
        return resultVariableTarget(java.util.Arrays.stream(variables).map(ParamExpr::named).toArray(ParamExpr[]::new));
    }

    /**
     * Creates a result clause without an {@code INTO} target.
     *
     * @param nodes result items
     * @return result clause
     */
    public static ResultClause result(Node... nodes) {
        var items = ResultItem.fromNodes(nodes);
        return ResultClause.of(items);
    }

    /**
     * Creates a result clause with a target.
     *
     * @param target result target
     * @param nodes  result items
     * @return result clause
     */
    public static ResultClause result(ResultTarget target, Node... nodes) {
        var items = ResultItem.fromNodes(nodes);
        return ResultClause.of(items, target);
    }

    /* ========================= Functions ========================= */

    /**
     * Creates a column that represents a function call.
     *
     * @param name a name of the function.
     * @param args an array of argument expressions for the function. An array can be empty if a function does not accept any arguments.
     * @return a function column.
     */
    public static FunctionExpr func(String name, Expression... args) {
        return FunctionExpr.of(QualifiedName.of(name.split("\\.")), Arrays.stream(args).map(FunctionExpr.Arg::from).toList(), null, null, null, null, null);
    }

    /**
     * Creates a SQL Server {@code LEN(...)} function call.
     *
     * @param expr string expression to measure.
     * @return SQL Server {@code LEN(...)} function expression.
     */
    public static FunctionExpr len(Expression expr) {
        return func("LEN", expr);
    }

    /**
     * Creates a SQL Server {@code DATALENGTH(...)} function call.
     *
     * @param expr expression whose storage length is required.
     * @return SQL Server {@code DATALENGTH(...)} function expression.
     */
    public static FunctionExpr dataLength(Expression expr) {
        return func("DATALENGTH", expr);
    }

    /**
     * Creates a SQL Server {@code GETDATE()} function call.
     *
     * @return SQL Server {@code GETDATE()} function expression.
     */
    public static FunctionExpr getDate() {
        return func("GETDATE");
    }

    /**
     * Creates a SQL Server {@code DATEADD(...)} function call.
     *
     * <p>The {@code datePart} argument is modeled as a string literal in SQM and
     * is rendered without quotes by the SQL Server renderer.</p>
     *
     * @param datePart SQL Server datepart token such as {@code day} or {@code month}.
     * @param number   increment expression.
     * @param date     date/time expression to shift.
     * @return SQL Server {@code DATEADD(...)} function expression.
     */
    public static FunctionExpr dateAdd(String datePart, Expression number, Expression date) {
        return func("DATEADD", lit(datePart), number, date);
    }

    /**
     * Creates a SQL Server {@code DATEDIFF(...)} function call.
     *
     * <p>The {@code datePart} argument is modeled as a string literal in SQM and
     * is rendered without quotes by the SQL Server renderer.</p>
     *
     * @param datePart SQL Server datepart token such as {@code day} or {@code month}.
     * @param start    start date/time expression.
     * @param end      end date/time expression.
     * @return SQL Server {@code DATEDIFF(...)} function expression.
     */
    public static FunctionExpr dateDiff(String datePart, Expression start, Expression end) {
        return func("DATEDIFF", lit(datePart), start, end);
    }

    /**
     * Creates a SQL Server {@code ISNULL(...)} function call.
     *
     * @param expr        expression to test for {@code NULL}.
     * @param replacement replacement expression when {@code expr} is {@code NULL}.
     * @return SQL Server {@code ISNULL(...)} function expression.
     */
    public static FunctionExpr isNullFn(Expression expr, Expression replacement) {
        return func("ISNULL", expr, replacement);
    }

    /**
     * Creates a SQL Server {@code STRING_AGG(...)} function call.
     *
     * @param expr      expression to aggregate.
     * @param separator separator expression inserted between aggregated values.
     * @return SQL Server {@code STRING_AGG(...)} function expression.
     */
    public static FunctionExpr stringAgg(Expression expr, Expression separator) {
        return func("STRING_AGG", expr, separator);
    }

    /**
     * Creates a bare operator name (for example {@code +}, {@code ->}, {@code @>}).
     *
     * @param symbol operator symbol token
     * @return operator name
     */
    public static OperatorName op(String symbol) {
        return OperatorName.of(symbol);
    }

    /**
     * Creates an {@code OPERATOR(schema.symbol)} operator name using a schema value.
     *
     * @param schema operator schema
     * @param symbol operator symbol token
     * @return operator name using {@code OPERATOR(...)} syntax
     */
    public static OperatorName op(String schema, String symbol) {
        return OperatorName.operator(QualifiedName.of(schema), symbol);
    }

    /**
     * Creates an {@code OPERATOR(schema.symbol)} operator name using a quote-aware schema path.
     *
     * @param schema operator schema path
     * @param symbol operator symbol token
     * @return operator name using {@code OPERATOR(...)} syntax
     */
    public static OperatorName op(QualifiedName schema, String symbol) {
        return OperatorName.operator(schema, symbol);
    }

    /**
     * Creates a function argument represented by a start '*'.
     *
     * @return a function argument.
     */
    public static FunctionExpr.Arg starArg() {
        return Expression.starArg();
    }

    /* ========================= Parameters ========================= */

    /**
     * Creates a new anonymous positional parameter with the given position.
     *
     * @return an anonymous positional parameter
     */
    public static AnonymousParamExpr param() {
        return AnonymousParamExpr.of();
    }

    /**
     * Creates a new ordinal parameter with the given index.
     *
     * @param index 1-based index of the parameter
     * @return a new ordinal parameter expression
     */
    public static OrdinalParamExpr param(int index) {
        return OrdinalParamExpr.of(index);
    }

    /**
     * Creates a new named parameter with the given canonical name.
     *
     * @param name parameter name without prefix
     * @return a named parameter expression
     */
    public static NamedParamExpr param(String name) {
        return NamedParamExpr.of(name);
    }

    private static String stripTableVariableSigil(String name) {
        if (name == null) {
            throw new NullPointerException("name");
        }
        return name.startsWith("@") ? name.substring(1) : name;
    }

    /* ========================= CASE ========================= */

    /**
     * Creates a column that represents a CASE statement.
     *
     * @param whens an array of WHEN...THEN groups.
     * @return a case column.
     */
    public static CaseExpr kase(WhenThen... whens) { // "case" is reserved in Java
        return CaseExpr.of(List.of(whens));
    }

    /**
     * Creates a WHEN...THEN statement used in the CASE.
     *
     * @param condition a condition used in the WHEN statement.
     * @param thenValue a value returned by the statement if the WHEN statement returns true.
     * @return a WhenThen object.
     */
    public static WhenThen when(Predicate condition, Expression thenValue) {
        return WhenThen.of(condition, thenValue);
    }

    /**
     * Creates a WHEN...THEN statement with only WHEN.
     *
     * @param condition a condition used in the WHEN statement.
     * @return a WhenThen object.
     */
    public static WhenThen when(Predicate condition) {
        return WhenThen.when(condition);
    }

    /* ========================= Filters (Column RHS values) ========================= */

    /**
     * Creates a single value.
     *
     * @param value a value.
     * @return Values that represents a single value.
     */
    public static LiteralExpr lit(Object value) {
        return Expression.literal(value);
    }

    /**
     * Creates a date literal expression.
     *
     * @param value literal value without surrounding quotes
     * @return a new {@link DateLiteralExpr}
     */
    public static DateLiteralExpr date(String value) {
        return DateLiteralExpr.of(value);
    }

    /**
     * Creates a time literal expression with the provided time zone spec.
     *
     * @param value        literal value without surrounding quotes
     * @param timeZoneSpec time zone clause
     * @return a new {@link TimeLiteralExpr}
     */
    public static TimeLiteralExpr time(String value, TimeZoneSpec timeZoneSpec) {
        return TimeLiteralExpr.of(value, timeZoneSpec);
    }

    /**
     * Creates a timestamp literal expression with the provided time zone spec.
     *
     * @param value        literal value without surrounding quotes
     * @param timeZoneSpec time zone clause
     * @return a new {@link TimestampLiteralExpr}
     */
    public static TimestampLiteralExpr timestamp(String value, TimeZoneSpec timeZoneSpec) {
        return TimestampLiteralExpr.of(value, timeZoneSpec);
    }

    /**
     * Creates a bit string literal expression.
     *
     * @param value literal value without surrounding quotes
     * @return a new {@link BitStringLiteralExpr}
     */
    public static BitStringLiteralExpr bit(String value) {
        return BitStringLiteralExpr.of(value);
    }

    /**
     * Creates a hex string literal expression.
     *
     * @param value literal value without surrounding quotes
     * @return a new {@link HexStringLiteralExpr}
     */
    public static HexStringLiteralExpr hex(String value) {
        return HexStringLiteralExpr.of(value);
    }

    /**
     * Creates an {@code INTERVAL '...'} literal without a qualifier.
     *
     * @param value interval literal value without surrounding quotes
     * @return interval literal expression
     */
    public static IntervalLiteralExpr interval(String value) {
        return IntervalLiteralExpr.of(value);
    }

    /**
     * Creates an {@code INTERVAL '...'} literal with a qualifier.
     *
     * @param value     interval literal value without surrounding quotes
     * @param qualifier interval qualifier such as {@code DAY}
     * @return interval literal expression
     */
    public static IntervalLiteralExpr interval(String value, String qualifier) {
        return IntervalLiteralExpr.of(value, qualifier);
    }

    /**
     * Creates a dollar-quoted string literal expression.
     *
     * @param tag   dollar tag (empty for {@code $$...$$})
     * @param value literal value without delimiters
     * @return a new {@link DollarStringLiteralExpr}
     */
    public static DollarStringLiteralExpr dollar(String tag, String value) {
        return DollarStringLiteralExpr.of(tag, value);
    }

    /**
     * Creates an escape string literal expression.
     *
     * @param value literal value without surrounding quotes
     * @return a new {@link EscapeStringLiteralExpr}
     */
    public static EscapeStringLiteralExpr escape(String value) {
        return EscapeStringLiteralExpr.of(value);
    }

    /**
     * Creates a list of values. Can be used in an IN filter.
     *
     * @param values an array of values.
     * @return Values that represents a list of values.
     */
    public static RowExpr row(Object... values) {
        return Expression.row(values);
    }

    /**
     * Creates a list of values. Can be used in an IN filter.
     *
     * @param values an array of values.
     * @return Values that represents a list of values.
     */
    public static RowExpr row(Expression... values) {
        return Expression.row(List.of(values));
    }

    /**
     * Creates a list of tuples.
     * For example: {@code WHERE (c1, c2) IN ((1, 2), (3, 4))}
     *
     * @param rows a list of tuples.
     * @return Values that represents a list of tuples.
     */
    public static RowListExpr rows(List<List<Object>> rows) {
        return Expression.rows(rows
            .stream()
            .map(items -> Expression.row(items.toArray()))
            .toList());
    }

    /**
     * Creates a list of tuples.
     * For example: {@code WHERE (c1, c2) IN ((1, 2), (3, 4))}
     *
     * @param rows a list of tuples.
     * @return Values that represents a list of tuples.
     */
    public static RowListExpr rows(RowExpr... rows) {
        return Expression.rows(List.of(rows));
    }

    /**
     * Creates an {@code UPDATE} assignment using a string column name and expression value.
     *
     * @param column target column name
     * @param value  assigned expression
     * @return an assignment
     */
    public static Assignment set(String column, Expression value) {
        return Assignment.of(Identifier.of(column), value);
    }

    /**
     * Creates an {@code UPDATE} assignment using a quote-aware column identifier.
     *
     * @param column target column identifier
     * @param value  assigned expression
     * @return an assignment
     */
    public static Assignment set(Identifier column, Expression value) {
        return Assignment.of(column, value);
    }

    /**
     * Creates an {@code UPDATE} assignment using a qualified target name.
     *
     * @param column target column qualified name
     * @param value  assigned expression
     * @return an assignment
     */
    public static Assignment set(QualifiedName column, Expression value) {
        return Assignment.of(column, value);
    }

    /**
     * Creates an {@code UPDATE} assignment using a table/alias and column name.
     *
     * @param qualifier table or alias qualifier
     * @param column    target column name
     * @param value     assigned expression
     * @return an assignment
     */
    public static Assignment set(String qualifier, String column, Expression value) {
        return set(QualifiedName.of(qualifier, column), value);
    }

    /**
     * Creates an {@code UPDATE} assignment using a table/alias and column name with a literal value.
     *
     * @param qualifier table or alias qualifier
     * @param column    target column name
     * @param value     assigned literal value
     * @return an assignment
     */
    public static Assignment set(String qualifier, String column, Object value) {
        return set(qualifier, column, lit(value));
    }

    /**
     * Creates an {@code UPDATE} assignment using a string column name and literal value.
     *
     * @param column target column name
     * @param value  assigned literal value
     * @return an assignment
     */
    public static Assignment set(String column, Object value) {
        return set(column, lit(value));
    }
    /* ========================= Arrays ========================= */

    /**
     * Creates an array constructor expression.
     *
     * @param elements array elements
     * @return array constructor expression
     */
    public static ArrayExpr array(Expression... elements) {
        return ArrayExpr.of(elements);
    }

    /**
     * Creates an array constructor expression.
     *
     * @param elements array elements
     * @return array constructor expression
     */
    public static ArrayExpr array(List<? extends Expression> elements) {
        return ArrayExpr.of(List.copyOf(elements));
    }

    /* ========================= TypeName ========================= */

    /**
     * Convenience factory for a qualified type name like {@code schema.type} or {@code int4}.
     *
     * @param parts identifier parts (dot-joined)
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(String... parts) {
        return TypeName.of(QualifiedName.of(List.of(parts)), null, List.of(), 0, TimeZoneSpec.NONE);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName) {
        return TypeName.of(qualifiedName, null, List.of(), 0, TimeZoneSpec.NONE);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param modifiers     optional type modifiers, such as {@code (10)} or {@code (10,2)}
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, List<Expression> modifiers) {
        return TypeName.of(qualifiedName, null, modifiers, 0, TimeZoneSpec.NONE);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param modifiers     optional type modifiers, such as {@code (10)} or {@code (10,2)}
     * @param arrayDims     number of array dimensions
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, List<Expression> modifiers, int arrayDims) {
        return TypeName.of(qualifiedName, null, modifiers, arrayDims, TimeZoneSpec.NONE);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param modifiers     optional type modifiers, such as {@code (10)} or {@code (10,2)}
     * @param arrayDims     number of array dimensions
     * @param timeZoneSpec  time zone clause specification
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, List<Expression> modifiers, int arrayDims, TimeZoneSpec timeZoneSpec) {
        return TypeName.of(qualifiedName, null, modifiers, arrayDims, timeZoneSpec);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param arrayDims     number of array dimensions
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, int arrayDims) {
        return TypeName.of(qualifiedName, null, List.of(), arrayDims, TimeZoneSpec.NONE);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param timeZoneSpec  time zone clause specification
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, TimeZoneSpec timeZoneSpec) {
        return TypeName.of(qualifiedName, null, List.of(), 0, timeZoneSpec);
    }

    /**
     * Convenience factory for a qualified type name using a quote-aware qualified path.
     *
     * @param qualifiedName quote-aware qualified type name
     * @param arrayDims     number of array dimensions
     * @param timeZoneSpec  time zone clause specification
     * @return a qualified {@link TypeName}
     */
    public static TypeName type(QualifiedName qualifiedName, int arrayDims, TimeZoneSpec timeZoneSpec) {
        return TypeName.of(qualifiedName, null, List.of(), arrayDims, timeZoneSpec);
    }

    /**
     * Convenience factory for a keyword type name like {@code double precision}.
     *
     * @param keyword keyword tokens (space-joined)
     * @return a keyword-based {@link TypeName}
     */
    public static TypeName type(TypeKeyword keyword) {
        return TypeName.of(null, keyword, List.of(), 0, TimeZoneSpec.NONE);
    }

    /**
     * Creates a cast expression.
     *
     * @param expr expression to cast
     * @param type target type
     * @return a cast expression
     */
    public static CastExpr cast(Expression expr, TypeName type) {
        return CastExpr.of(expr, type);
    }

    /**
     * Creates a string concatenation expression.
     *
     * @param args concatenated expressions
     * @return concatenation expression
     */
    public static ConcatExpr concat(Expression... args) {
        return ConcatExpr.of(args);
    }

    /**
     * Creates a string concatenation expression.
     *
     * @param args concatenated expressions
     * @return concatenation expression
     */
    public static ConcatExpr concat(List<Expression> args) {
        return ConcatExpr.of(args);
    }

    /* ========================= Joins ========================= */

    /**
     * Creates an inner join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static OnJoin inner(TableRef table) {
        return Join.inner(table);
    }

    /**
     * Creates a left join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static OnJoin left(TableRef table) {
        return Join.left(table);
    }

    /**
     * Creates a right join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static OnJoin right(TableRef table) {
        return Join.right(table);
    }

    /**
     * Creates a full join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static OnJoin full(TableRef table) {
        return Join.full(table);
    }

    /**
     * Creates a cross join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static CrossJoin cross(TableRef table) {
        return Join.cross(table);
    }

    /**
     * Creates a MySQL {@code STRAIGHT_JOIN} with the provided table.
     *
     * @param table a table to join with.
     * @return a straight join.
     */
    public static OnJoin straight(TableRef table) {
        return OnJoin.of(table, JoinKind.STRAIGHT, null);
    }

    /**
     * Creates a natural join with the provided table.
     *
     * @param table a table to join with.
     * @return a table join.
     */
    public static NaturalJoin natural(TableRef table) {
        return Join.natural(table);
    }

    /* ========================= GROUP BY / ORDER BY ========================= */

    /**
     * Creates a grouping set item, for example {@code (a, b)} or {@code ()}.
     *
     * @param items grouping item inputs inside the set
     * @return a grouping set item
     */
    public static GroupItem groupingSet(Object... items) {
        return GroupItem.groupingSet(Arrays.stream(items).map(GroupItem::from).toList());
    }

    /**
     * Creates a {@code GROUPING SETS (...)} item.
     *
     * @param sets grouping set inputs
     * @return a grouping sets item
     */
    public static GroupItem groupingSets(Object... sets) {
        return GroupItem.groupingSets(Arrays.stream(sets).map(GroupItem::from).toList());
    }

    /**
     * Creates a {@code ROLLUP (...)} item.
     *
     * @param items grouping item inputs inside the rollup
     * @return a rollup item
     */
    public static GroupItem rollup(Object... items) {
        return GroupItem.rollup(Arrays.stream(items).map(GroupItem::from).toList());
    }

    /**
     * Creates a {@code CUBE (...)} item.
     *
     * @param items grouping item inputs inside the cube
     * @return a cube item
     */
    public static GroupItem cube(Object... items) {
        return GroupItem.cube(Arrays.stream(items).map(GroupItem::from).toList());
    }

    /**
     * Creates an order by item from the ordinal value.
     * For example: {@code ORDER BY 1, 2, 3}
     *
     * @param ordinal an ordinal value.
     * @return an order by item.
     */
    public static OrderItem order(int ordinal) {
        return OrderItem.of(ordinal);
    }

    /**
     * Creates an order by item from the ordinal value in ASC order.
     * For example: {@code ORDER BY 1, 2, 3}
     *
     * @param ordinal an ordinal value.
     * @return an order by item.
     */
    public static OrderItem asc(int ordinal) {
        return OrderItem.of(ordinal).asc();
    }

    /**
     * Creates an order by item from the ordinal value in DESC order.
     * For example: {@code ORDER BY 1, 2, 3}
     *
     * @param ordinal an ordinal value.
     * @return an order by item.
     */
    public static OrderItem desc(int ordinal) {
        return OrderItem.of(ordinal).desc();
    }

    /**
     * Creates OrderBy statement from the list of provided items.
     *
     * @param items a list of OrderBy item inputs.
     * @return an OrderBy statement.
     */
    public static OrderBy orderBy(Object... items) {
        return OrderBy.from(items);
    }

    /* ========================= WINDOW clause (named windows on SELECT) ========================= */

    /**
     * Creates a named window definition in the {@code WINDOW} clause.
     * <p>Example SQL:</p>
     * <pre>
     * WINDOW w AS (PARTITION BY dept ORDER BY salary)
     * </pre>
     *
     * @param name the window name
     * @param spec the underlying window specification
     * @return a new {@link WindowDef}
     */
    public static WindowDef window(String name, OverSpec.Def spec) {
        return WindowDef.of(Identifier.of(name), spec);
    }

    /**
     * Creates a named window definition with {@code PARTITION BY}.
     * <p>Example SQL:</p>
     * <pre>
     * WINDOW w AS (PARTITION BY dept)
     * </pre>
     *
     * @param name        the window name
     * @param partitionBy the partition-by specification
     * @return a new {@link WindowDef}
     */
    public static WindowDef window(String name, PartitionBy partitionBy) {
        return WindowDef.of(Identifier.of(name), OverSpec.def(partitionBy, null, null, null));
    }

    /**
     * Creates a named window definition with {@code PARTITION BY} and {@code ORDER BY}.
     * <p>Example SQL:</p>
     * <pre>
     * WINDOW w AS (PARTITION BY dept ORDER BY salary DESC)
     * </pre>
     *
     * @param name        the window name
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @return a new {@link WindowDef}
     */
    public static WindowDef window(String name, PartitionBy partitionBy, OrderBy orderBy) {
        return WindowDef.of(Identifier.of(name), OverSpec.def(partitionBy, orderBy, null, null));
    }

    /**
     * Creates a named window definition with a frame specification.
     * <p>Example SQL:</p>
     * <pre>
     * WINDOW w AS (PARTITION BY dept ORDER BY ts ROWS 5 PRECEDING)
     * </pre>
     *
     * @param name        the window name
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @param frame       the frame specification
     * @return a new {@link WindowDef}
     */
    public static WindowDef window(String name, PartitionBy partitionBy, OrderBy orderBy, FrameSpec frame) {
        return WindowDef.of(Identifier.of(name), OverSpec.def(partitionBy, orderBy, frame, null));
    }

    /**
     * Creates a named window definition with a frame and an exclusion clause.
     * <p>Example SQL:</p>
     * <pre>
     * WINDOW w AS (PARTITION BY dept ORDER BY ts ROWS BETWEEN 1 PRECEDING AND 1 FOLLOWING EXCLUDE TIES)
     * </pre>
     *
     * @param name        the window name
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @param frame       the frame specification
     * @param exclude     the exclusion clause
     * @return a new {@link WindowDef}
     */
    public static WindowDef window(String name, PartitionBy partitionBy, OrderBy orderBy, FrameSpec frame, OverSpec.Exclude exclude) {
        return WindowDef.of(Identifier.of(name), OverSpec.def(partitionBy, orderBy, frame, exclude));
    }

    /* ========================= OVER (attach to FunctionExpr) ========================= */

    /**
     * References a named window from the {@code WINDOW} clause.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(salary) OVER w
     * </pre>
     *
     * @param windowName the name of the referenced window
     * @return an {@link OverSpec.Ref}
     */
    public static OverSpec.Ref over(String windowName) {
        return OverSpec.ref(Identifier.of(windowName));
    }

    /**
     * Creates an empty inline {@code OVER()} specification.
     *
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over() {
        return OverSpec.def((Identifier) null, null, null, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with {@code PARTITION BY}.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (PARTITION BY acct)
     * </pre>
     *
     * @param partitionBy the partition-by specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(PartitionBy partitionBy) {
        return OverSpec.def(partitionBy, null, null, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with {@code PARTITION BY} and {@code ORDER BY}.
     * <p>Example SQL:</p>
     * <pre>
     * RANK() OVER (PARTITION BY dept ORDER BY salary DESC)
     * </pre>
     *
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(PartitionBy partitionBy, OrderBy orderBy) {
        return OverSpec.def(partitionBy, orderBy, null, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification including a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (PARTITION BY acct ORDER BY ts ROWS 5 PRECEDING)
     * </pre>
     *
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @param frame       the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(PartitionBy partitionBy, OrderBy orderBy, FrameSpec frame) {
        return OverSpec.def(partitionBy, orderBy, frame, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification including a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (PARTITION BY acct ORDER BY ts ROWS 5 PRECEDING)
     * </pre>
     *
     * @param partitionBy the partition-by specification
     * @param frame       the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(PartitionBy partitionBy, FrameSpec frame) {
        return OverSpec.def(partitionBy, null, frame, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification including a frame and an exclusion clause.
     * <p>Example SQL:</p>
     * <pre>
     * RANK() OVER (PARTITION BY grp ORDER BY score DESC GROUPS BETWEEN 1 PRECEDING AND 1 FOLLOWING EXCLUDE TIES)
     * </pre>
     *
     * @param partitionBy the partition-by specification
     * @param orderBy     the order-by specification
     * @param frame       the frame specification
     * @param exclude     the exclusion clause
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(PartitionBy partitionBy, OrderBy orderBy, FrameSpec frame, OverSpec.Exclude exclude) {
        return OverSpec.def(partitionBy, orderBy, frame, exclude);
    }

    /**
     * Creates an {@code OVER(...)} specification extending a base window name.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(salary) OVER (w ORDER BY ts)
     * </pre>
     *
     * @param baseWindow the referenced base window name
     * @param orderBy    an additional order-by clause
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(String baseWindow, OrderBy orderBy) {
        return OverSpec.def(Identifier.of(baseWindow), orderBy, null, null);
    }

    /**
     * Creates an {@code OVER(...)} definition extending only a base window name.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(salary) OVER (w)
     * </pre>
     *
     * @param baseWindow the referenced base window name
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def overDef(String baseWindow) {
        return OverSpec.def(Identifier.of(baseWindow), null, null, null);
    }

    /**
     * Creates an {@code OVER(...)} specification extending a base window name with a frame.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (w ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)
     * </pre>
     *
     * @param baseWindow the referenced base window name
     * @param orderBy    an optional order-by clause
     * @param frame      the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(String baseWindow, OrderBy orderBy, FrameSpec frame) {
        return OverSpec.def(Identifier.of(baseWindow), orderBy, frame, null);
    }

    /**
     * Creates an {@code OVER(...)} specification extending a base window name with a frame.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (w ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)
     * </pre>
     *
     * @param baseWindow the referenced base window name
     * @param frame      the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(String baseWindow, FrameSpec frame) {
        return OverSpec.def(Identifier.of(baseWindow), null, frame, null);
    }

    /**
     * Creates an {@code OVER(...)} specification extending a base window with a frame and exclusion.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (w ROWS BETWEEN 2 PRECEDING AND 2 FOLLOWING EXCLUDE CURRENT ROW)
     * </pre>
     *
     * @param baseWindow the base window name
     * @param orderBy    an optional order-by clause
     * @param frame      the frame specification
     * @param exclude    the exclusion clause
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(String baseWindow, OrderBy orderBy, FrameSpec frame, OverSpec.Exclude exclude) {
        return OverSpec.def(Identifier.of(baseWindow), orderBy, frame, exclude);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with {@code ORDER BY}.
     * <p>Example SQL:</p>
     * <pre>
     * ROW_NUMBER() OVER (ORDER BY created_at DESC)
     * </pre>
     *
     * @param orderBy the order-by specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(OrderBy orderBy) {
        return OverSpec.def((Identifier) null, orderBy, null, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with {@code ORDER BY} and frame.
     *
     * @param orderBy the order-by specification
     * @param frame   the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(OrderBy orderBy, FrameSpec frame) {
        return OverSpec.def((Identifier) null, orderBy, frame, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with {@code ORDER BY}, frame and exclusion.
     *
     * @param orderBy the order-by specification
     * @param frame   the frame specification
     * @param exclude the exclusion clause
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(OrderBy orderBy, FrameSpec frame, OverSpec.Exclude exclude) {
        return OverSpec.def((Identifier) null, orderBy, frame, exclude);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with frame.
     *
     * @param frame the frame specification
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(FrameSpec frame) {
        return OverSpec.def((Identifier) null, null, frame, null);
    }

    /**
     * Creates an inline {@code OVER(...)} specification with frame and exclusion.
     *
     * @param frame   the frame specification
     * @param exclude the exclusion clause
     * @return an {@link OverSpec.Def}
     */
    public static OverSpec.Def over(FrameSpec frame, OverSpec.Exclude exclude) {
        return OverSpec.def((Identifier) null, null, frame, exclude);
    }

    /* ========================= PARTITION BY ========================= */

    /**
     * Creates a {@code PARTITION BY} clause listing one or more expressions.
     * <p>Example SQL:</p>
     * <pre>
     * PARTITION BY dept, region
     * </pre>
     *
     * @param items expressions to partition by
     * @return a {@link PartitionBy} object
     */
    public static PartitionBy partition(Expression... items) {
        return PartitionBy.of(items);
    }

    /* ========================= FRAME: Single ========================= */

    /**
     * Creates a single-bound frame with the {@code ROWS} unit.
     * <p>Example SQL:</p>
     * <pre>
     * ROWS 5 PRECEDING
     * </pre>
     *
     * @param b the frame bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec rows(BoundSpec b) {
        return FrameSpec.single(FrameSpec.Unit.ROWS, b);
    }

    /**
     * Creates a single-bound frame with the {@code RANGE} unit.
     * <p>Example SQL:</p>
     * <pre>
     * RANGE UNBOUNDED PRECEDING
     * </pre>
     *
     * @param b the frame bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec range(BoundSpec b) {
        return FrameSpec.single(FrameSpec.Unit.RANGE, b);
    }

    /**
     * Creates a single-bound frame with the {@code GROUPS} unit.
     * <p>Example SQL:</p>
     * <pre>
     * GROUPS CURRENT ROW
     * </pre>
     *
     * @param b the frame bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec groups(BoundSpec b) {
        return FrameSpec.single(FrameSpec.Unit.GROUPS, b);
    }

    /* ========================= FRAME: Between ========================= */

    /**
     * Creates a two-bound frame with {@code ROWS BETWEEN ... AND ...}.
     * <p>Example SQL:</p>
     * <pre>
     * ROWS BETWEEN 2 PRECEDING AND CURRENT ROW
     * </pre>
     *
     * @param start the start bound
     * @param end   the end bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec rows(BoundSpec start, BoundSpec end) {
        return FrameSpec.between(FrameSpec.Unit.ROWS, start, end);
    }

    /**
     * Creates a two-bound frame with {@code RANGE BETWEEN ... AND ...}.
     * <p>Example SQL:</p>
     * <pre>
     * RANGE BETWEEN UNBOUNDED PRECEDING AND 3 FOLLOWING
     * </pre>
     *
     * @param start the start bound
     * @param end   the end bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec range(BoundSpec start, BoundSpec end) {
        return FrameSpec.between(FrameSpec.Unit.RANGE, start, end);
    }

    /**
     * Creates a two-bound frame with {@code GROUPS BETWEEN ... AND ...}.
     * <p>Example SQL:</p>
     * <pre>
     * GROUPS BETWEEN 1 PRECEDING AND 1 FOLLOWING
     * </pre>
     *
     * @param start the start bound
     * @param end   the end bound
     * @return a {@link FrameSpec} instance
     */
    public static FrameSpec groups(BoundSpec start, BoundSpec end) {
        return FrameSpec.between(FrameSpec.Unit.GROUPS, start, end);
    }

    /* ========================= BOUNDS ========================= */

    /**
     * Creates an {@code UNBOUNDED PRECEDING} bound.
     * <p>Example SQL:</p>
     * <pre>
     * UNBOUNDED PRECEDING
     * </pre>
     *
     * @return a {@link BoundSpec.UnboundedPreceding} instance
     */
    public static BoundSpec unboundedPreceding() {
        return BoundSpec.unboundedPreceding();
    }

    /**
     * Creates an {@code n PRECEDING} bound.
     * <p>Example SQL:</p>
     * <pre>
     * 5 PRECEDING
     * </pre>
     *
     * @param n number of preceding rows
     * @return a {@link BoundSpec.Preceding} instance
     */
    public static BoundSpec preceding(int n) {
        return BoundSpec.preceding(lit(n));
    }

    /**
     * Creates an {@code expr PRECEDING} bound.
     *
     * @param expr bound expression
     * @return a {@link BoundSpec.Preceding} instance
     */
    public static BoundSpec preceding(Expression expr) {
        return BoundSpec.preceding(expr);
    }

    /**
     * Creates a {@code CURRENT ROW} bound.
     * <p>Example SQL:</p>
     * <pre>
     * CURRENT ROW
     * </pre>
     *
     * @return a {@link BoundSpec.CurrentRow} instance
     */
    public static BoundSpec currentRow() {
        return BoundSpec.currentRow();
    }

    /**
     * Creates an {@code n FOLLOWING} bound.
     * <p>Example SQL:</p>
     * <pre>
     * 3 FOLLOWING
     * </pre>
     *
     * @param n number of following rows
     * @return a {@link BoundSpec.Following} instance
     */
    public static BoundSpec following(int n) {
        return BoundSpec.following(lit(n));
    }

    /**
     * Creates an {@code expr FOLLOWING} bound.
     *
     * @param expr bound expression
     * @return a {@link BoundSpec.Following} instance
     */
    public static BoundSpec following(Expression expr) {
        return BoundSpec.following(expr);
    }

    /**
     * Creates an {@code UNBOUNDED FOLLOWING} bound.
     * <p>Example SQL:</p>
     * <pre>
     * UNBOUNDED FOLLOWING
     * </pre>
     *
     * @return a {@link BoundSpec.UnboundedFollowing} instance
     */
    public static BoundSpec unboundedFollowing() {
        return BoundSpec.unboundedFollowing();
    }

    /* ========================= EXCLUDE ========================= */

    /**
     * Represents the {@code EXCLUDE CURRENT ROW} clause in a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * EXCLUDE CURRENT ROW
     * </pre>
     *
     * @return {@link OverSpec.Exclude#CURRENT_ROW}
     */
    public static OverSpec.Exclude excludeCurrentRow() {
        return OverSpec.Exclude.CURRENT_ROW;
    }

    /**
     * Represents the {@code EXCLUDE GROUP} clause in a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * EXCLUDE GROUP
     * </pre>
     *
     * @return {@link OverSpec.Exclude#GROUP}
     */
    public static OverSpec.Exclude excludeGroup() {
        return OverSpec.Exclude.GROUP;
    }

    /**
     * Represents the {@code EXCLUDE TIES} clause in a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * EXCLUDE TIES
     * </pre>
     *
     * @return {@link OverSpec.Exclude#TIES}
     */
    public static OverSpec.Exclude excludeTies() {
        return OverSpec.Exclude.TIES;
    }

    /**
     * Represents the {@code EXCLUDE NO OTHERS} clause in a window frame.
     * <p>Example SQL:</p>
     * <pre>
     * EXCLUDE NO OTHERS
     * </pre>
     *
     * @return {@link OverSpec.Exclude#NO_OTHERS}
     */
    public static OverSpec.Exclude excludeNoOthers() {
        return OverSpec.Exclude.NO_OTHERS;
    }


    /* ========================= Predicate ========================= */

    /**
     * Creates a negate predicate for the provided predicate.
     *
     * @param predicate a predicate to negate.
     * @return A newly created instance of a predicate.
     */
    public static NotPredicate not(Predicate predicate) {
        return Predicate.not(predicate);
    }

    /**
     * Creates a unary predicate.
     *
     * @param expr a boolean expression: TRUE, FALSE or a boolean column.
     * @return a new instance of the unary predicate.
     */
    public static UnaryPredicate unary(Expression expr) {
        return Predicate.unary(expr);
    }

    /**
     * Creates EXISTS predicate.
     * <p>For example:</p>
     * <pre>
     *     {@code
     *     SELECT *
     *     FROM customers c
     *     WHERE EXISTS (
     *         SELECT 1
     *         FROM orders o
     *         WHERE o.customer_id = c.id
     *     );
     *     }
     * </pre>
     *
     * @param subquery a sub query which result to check.
     * @return A newly created EXISTS predicate.
     */
    public static ExistsPredicate exists(Query subquery) {
        return Predicate.exists(subquery);
    }

    /**
     * Creates NOT EXISTS predicate.
     * <p>For example:</p>
     * <pre>
     *     {@code
     *     SELECT *
     *     FROM customers c
     *     WHERE NOT EXISTS (
     *         SELECT 1
     *         FROM orders o
     *         WHERE o.customer_id = c.id
     *     );
     *     }
     * </pre>
     *
     * @param subquery a sub query which result to check.
     * @return A newly created NOT EXISTS predicate.
     */
    public static ExistsPredicate notExists(Query subquery) {
        return Predicate.notExists(subquery);
    }    /* ========================= DML ========================= */

    /**
     * Creates an {@link InsertStatement} builder for the provided table.
     *
     * @param table target table
     * @return an insert statement builder
     */
    public static InsertStatement.Builder insert(Table table) {
        return InsertStatement.builder(table);
    }

    /**
     * Creates an {@link InsertStatement} builder for the provided table name.
     *
     * @param table target table name
     * @return an insert statement builder
     */
    public static InsertStatement.Builder insert(String table) {
        return insert(tbl(table));
    }

    /**
     * Creates an {@link UpdateStatement} builder for the provided table.
     *
     * @param table target table
     * @return an update statement builder
     */
    public static UpdateStatement.Builder update(Table table) {
        return UpdateStatement.builder(table);
    }

    /**
     * Creates an {@link UpdateStatement} builder for the provided table name.
     *
     * @param table target table name
     * @return an update statement builder
     */
    public static UpdateStatement.Builder update(String table) {
        return update(tbl(table));
    }

    /**
     * Creates a {@link DeleteStatement} builder for the provided table.
     *
     * @param table target table
     * @return a delete statement builder
     */
    public static DeleteStatement.Builder delete(Table table) {
        return DeleteStatement.builder(table);
    }

    /**
     * Creates a {@link DeleteStatement} builder for the provided table name.
     *
     * @param table target table name
     * @return a delete statement builder
     */
    public static DeleteStatement.Builder delete(String table) {
        return delete(tbl(table));
    }

    /**
     * Creates a {@link MergeStatement} builder for the provided target table.
     *
     * @param table merge target table
     * @return a merge statement builder
     */
    public static MergeStatement.Builder merge(Table table) {
        return MergeStatement.builder(table);
    }

    /**
     * Creates a {@link MergeStatement} builder for the provided target table name.
     *
     * @param table merge target table name
     * @return a merge statement builder
     */
    public static MergeStatement.Builder merge(String table) {
        return merge(tbl(table));
    }


    /* ========================= Query ========================= */

    /**
     * Creates a sub query value.
     * For example: {@code WHERE c1 IN (SELECT ID FROM t)}
     *
     * @param subquery a sbu query.
     * @return Values that represents a sub query.
     */
    public static QueryExpr expr(Query subquery) {
        return QueryExpr.of(subquery);
    }

    /**
     * Creates a {@link SelectQuery} with the list of expressions.
     *
     * @param nodes a list of expressions to select.
     * @return a query.
     */
    public static SelectQueryBuilder select(Node... nodes) {
        return Query.select(nodes);
    }

    /**
     * Creates a query that represents a WITH statement.
     *
     * @param ctes a list of CTE queries.
     * @return a WITH query.
     */
    public static WithQuery with(CteDef... ctes) {
        return Query.with(ctes);
    }

    /**
     * Creates a query that represents a CTE statement.
     * <p>Example of the CTE statement inside the WITH:</p>
     * <pre>
     *     {@code
     *     TABLE1 AS (
     *        SELECT * FROM SCHEMA.TABLE1
     *     )
     *     }
     * </pre>
     *
     * @param name the name of the CTE statement (TABLE1 in the example).
     * @return a CTE query.
     */
    public static CteDef cte(String name) {
        return Query.cte(Identifier.of(name));
    }

    /**
     * Creates a query that represents a CTE statement.
     * <p>Example of the CTE statement inside the WITH:</p>
     * <pre>
     *     {@code
     *     TABLE1 AS (
     *        SELECT * FROM SCHEMA.TABLE1
     *     )
     *     }
     * </pre>
     *
     * @param name the name of the CTE statement (TABLE1 in the example).
     * @param body a sub query wrapped by the CTE.
     * @return a CTE query.
     */
    public static CteDef cte(String name, Query body) {
        return Query.cte(Identifier.of(name), body);
    }

    /**
     * Creates a query that represents a CTE statement.
     *
     * @param name the name of the CTE statement.
     * @param body a statement wrapped by the CTE.
     * @return a CTE query.
     */
    public static CteDef cte(String name, Statement body) {
        return Query.cte(Identifier.of(name), body);
    }

    /**
     * Creates a CTE while preserving identifier quoting.
     *
     * @param name quote-aware CTE name
     * @param body statement wrapped by the CTE
     * @return CTE definition
     */
    public static CteDef cte(Identifier name, Statement body) {
        return Query.cte(name, body);
    }

    /**
     * Creates a CTE definition with the provided name and materialization hint.
     * <p>Example:</p>
     * <pre>
     *     {@code
     *     WITH cte AS MATERIALIZED (SELECT ...)
     *     }
     * </pre>
     *
     * @param name            the CTE name.
     * @param body            a sub query wrapped by the CTE.
     * @param columnAliases   a list of column aliases.
     * @param materialization materialization hint.
     * @return a CTE definition.
     */
    public static CteDef cte(String name, Query body, List<String> columnAliases, CteDef.Materialization materialization) {
        return Query.cte(
            Identifier.of(name),
            body,
            columnAliases == null ? null : columnAliases.stream().map(Identifier::of).toList(),
            materialization
        );
    }

    /**
     * Creates a CTE definition with the provided name and materialization hint.
     *
     * @param name            the CTE name.
     * @param body            a statement wrapped by the CTE.
     * @param columnAliases   a list of column aliases.
     * @param materialization materialization hint.
     * @return a CTE definition.
     */
    public static CteDef cte(String name, Statement body, List<String> columnAliases, CteDef.Materialization materialization) {
        return Query.cte(
            Identifier.of(name),
            body,
            columnAliases == null ? null : columnAliases.stream().map(Identifier::of).toList(),
            materialization
        );
    }

    /**
     * Creates a CTE definition with the provided name and materialization hint.
     * <p>Example:</p>
     * <pre>
     *     {@code
     *     WITH cte AS MATERIALIZED (SELECT ...)
     *     }
     * </pre>
     *
     * @param name          the CTE name.
     * @param body          a sub query wrapped by the CTE.
     * @param columnAliases a list of column aliases.
     * @return a CTE definition.
     */
    public static CteDef cte(String name, Query body, List<String> columnAliases) {
        return Query.cte(
            Identifier.of(name),
            body,
            columnAliases == null ? null : columnAliases.stream().map(Identifier::of).toList()
        );
    }

    /**
     * Creates a CTE definition with the provided name and column aliases.
     *
     * @param name          the CTE name.
     * @param body          a statement wrapped by the CTE.
     * @param columnAliases a list of column aliases.
     * @return a CTE definition.
     */
    public static CteDef cte(String name, Statement body, List<String> columnAliases) {
        return Query.cte(
            Identifier.of(name),
            body,
            columnAliases == null ? null : columnAliases.stream().map(Identifier::of).toList()
        );
    }

    /**
     * Creates plain {@code DISTINCT} specification.
     *
     * @return a {@link DistinctSpec} representing {@code DISTINCT}
     */
    public static DistinctSpec distinct() {
        return DistinctSpec.TRUE;
    }

    /**
     * Creates {@code DISTINCT ON (...)} specification.
     *
     * @param items distinct expressions
     * @return a {@link DistinctSpec} representing {@code DISTINCT ON}
     */
    public static DistinctSpec distinctOn(Expression... items) {
        return DistinctSpec.on(List.of(items));
    }

    /**
     * Creates a plain {@code TOP (<count>)} specification.
     *
     * @param count top-count expression
     * @return top specification
     */
    public static TopSpec top(Expression count) {
        return TopSpec.of(count);
    }

    /**
     * Creates a plain {@code TOP (<count>)} specification using an expression.
     *
     * @param count    top count expression
     * @param percent  whether {@code PERCENT} is present
     * @param withTies whether {@code WITH TIES} is present
     * @return top specification
     */
    public static TopSpec top(Expression count, boolean percent, boolean withTies) {
        return TopSpec.of(count, percent, withTies);
    }

    /**
     * Creates a plain {@code TOP (<count>)} specification.
     *
     * @param count top-count value
     * @return top specification
     */
    public static TopSpec top(long count) {
        return top(lit(count));
    }

    /**
     * Creates a {@code TOP (<count>) PERCENT} specification.
     *
     * @param count top-count expression
     * @return top specification
     */
    public static TopSpec topPercent(Expression count) {
        return TopSpec.of(count, true, false);
    }

    /**
     * Creates a {@code TOP (<count>) WITH TIES} specification.
     *
     * @param count top-count expression
     * @return top specification
     */
    public static TopSpec topWithTies(Expression count) {
        return TopSpec.of(count, false, true);
    }

    /**
     * Creates a LIMIT/OFFSET specification.
     *
     * @param limit  limit expression, may be null
     * @param offset offset expression, may be null
     * @return a limit/offset spec
     */
    public static LimitOffset limitOffset(Expression limit, Expression offset) {
        return LimitOffset.of(limit, offset);
    }

    /**
     * Creates {@code LIMIT ALL} specification.
     *
     * @return a limit/offset spec with {@code LIMIT ALL}
     */
    public static LimitOffset limitAll() {
        return LimitOffset.all();
    }

    /**
     * Creates {@code LIMIT ALL OFFSET <expr>} specification.
     *
     * @param offset offset expression
     * @return a limit/offset spec with {@code LIMIT ALL} and offset
     */
    public static LimitOffset limitAll(Expression offset) {
        return LimitOffset.of(null, offset, true);
    }

    /**
     * Creates a composite query consisting of a list of sub queries and operators between them.
     * <p>Example:</p>
     * <pre>
     *     {@code
     *     (SELECT * FROM TABLE1)
     *     UNION
     *     (SELECT * FROM TABLE2)
     *     INTERSECT
     *     (SELECT * FROM TABLE3)
     *     }
     * </pre>
     *
     * @param terms a list of sub queries.
     * @param ops   a list of operators. See {@link SetOperator}
     * @return a composite query.
     */
    public static CompositeQuery compose(List<Query> terms, List<SetOperator> ops) {
        return Query.compose(terms, ops);
    }

    /**
     * Creates a set query with result-level ordering and pagination.
     *
     * @param terms query terms
     * @param ops set operators between terms
     * @param orderBy result-level ordering, or {@code null}
     * @param limitOffset result-level pagination, or {@code null}
     * @return the composite query
     */
    public static CompositeQuery compose(List<Query> terms, List<SetOperator> ops, OrderBy orderBy, LimitOffset limitOffset) {
        return Query.compose(terms, ops, orderBy, limitOffset);
    }

    /* ========================= Locking Clause ========================= */

    /**
     * Returns the UPDATE lock mode for SELECT locking clauses.
     *
     * <p>Corresponds to {@code FOR UPDATE}.</p>
     *
     * @return UPDATE lock mode
     */
    public static LockMode update() {
        return LockMode.UPDATE;
    }

    /**
     * Returns the NO KEY UPDATE lock mode for SELECT locking clauses.
     *
     * <p>Corresponds to {@code FOR NO KEY UPDATE}.</p>
     *
     * @return NO KEY UPDATE lock mode
     */
    public static LockMode noKeyUpdate() {
        return LockMode.NO_KEY_UPDATE;
    }

    /**
     * Returns the SHARE lock mode for SELECT locking clauses.
     *
     * <p>Corresponds to {@code FOR SHARE}.</p>
     *
     * @return SHARE lock mode
     */
    public static LockMode share() {
        return LockMode.SHARE;
    }

    /**
     * Returns the KEY SHARE lock mode for SELECT locking clauses.
     *
     * <p>Corresponds to {@code FOR KEY SHARE}.</p>
     *
     * @return KEY SHARE lock mode
     */
    public static LockMode keyShare() {
        return LockMode.KEY_SHARE;
    }

    /**
     * Returns the bounded WAIT lock behavior.
     *
     * <p>Use with {@link io.sqm.core.SelectQueryBuilder#lockFor(LockMode, List, LockWaitMode, Expression)}
     * to model dialects such as Oracle that support {@code FOR UPDATE WAIT n}.</p>
     *
     * @return WAIT lock behavior
     */
    public static LockWaitMode waitLock() {
        return LockWaitMode.WAIT;
    }

    /**
     * Creates lock targets for a FOR ... OF locking clause.
     *
     * <p>Each identifier must refer to a table name or table alias visible
     * in the FROM clause.</p>
     *
     * <p>Example:</p>
     * <pre>
     * lockFor(update(), ofTables("t1", "orders"), false, false)
     * </pre>
     *
     * @param identifiers table names or aliases
     * @return list of lock targets
     * @throws IllegalArgumentException if any identifier is null or blank
     */
    public static List<LockTarget> ofTables(String... identifiers) {
        List<LockTarget> targets = new ArrayList<>(identifiers.length);
        for (String id : identifiers) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(
                    "Lock target identifier cannot be null or blank"
                );
            }
            targets.add(LockTarget.of(Identifier.of(id)));
        }
        return targets;
    }

    /**
     * Creates lock targets for a FOR ... OF locking clause with the provided {@link QuoteStyle}.
     *
     * <p>Each identifier must refer to a table name or table alias visible
     * in the FROM clause.</p>
     *
     * <p>Example:</p>
     * <pre>
     * lockFor(update(), ofTables("t1", "orders"), false, false)
     * </pre>
     *
     * @param quoteStyle  quote style to user for table identifiers.
     * @param identifiers table names or aliases
     * @return list of lock targets
     * @throws IllegalArgumentException if any identifier is null or blank
     */
    public static List<LockTarget> ofTables(QuoteStyle quoteStyle, String... identifiers) {
        List<LockTarget> targets = new ArrayList<>(identifiers.length);
        for (String id : identifiers) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(
                    "Lock target identifier cannot be null or blank"
                );
            }
            targets.add(LockTarget.of(Identifier.of(id, quoteStyle)));
        }
        return targets;
    }
}
