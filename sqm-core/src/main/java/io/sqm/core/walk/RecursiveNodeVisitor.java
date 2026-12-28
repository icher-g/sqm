package io.sqm.core.walk;

import io.sqm.core.*;

/**
 * Base visitor that walks the node tree recursively.
 *
 * @param <R> visitor result type
 */
public abstract class RecursiveNodeVisitor<R> implements NodeVisitor<R> {

    /**
     * Creates a recursive node visitor.
     */
    protected RecursiveNodeVisitor() {
    }

    /**
     * Walks a tree starting with the supplied root.
     * The root and visited descendants pass through {@link #accept(Node)}.
     *
     * @param root the root node, or {@code null} for an empty traversal
     * @return the visitor result for the root, or {@code null} for an empty traversal
     */
    public R walk(Node root) {
        return accept(root);
    }

    /**
     * Returns the default result for visitor methods.
     *
     * @return default result
     */
    protected abstract R defaultResult();

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitModelColumn(ModelColumn node) {
        accept(node.expression());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellRefExpr(CellRefExpr node) {
        node.selectors().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellTarget(CellTarget node) {
        node.addresses().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitModelAggregateExpr(ModelAggregateExpr node) {
        accept(node.aggregate());
        node.selectors().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCurrentDimensionExpr(CurrentDimensionExpr node) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitIterationNumberExpr(IterationNumberExpr node) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPreviousModelValueExpr(PreviousModelValueExpr node) {
        accept(node.cell());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPresenceValueExpr(PresenceValueExpr node) {
        accept(node.cell());
        accept(node.whenPresent());
        accept(node.whenAbsent());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellPresentPredicate(CellPresentPredicate node) {
        accept(node.cell());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitIterationSpec(IterationSpec node) {
        accept(node.limit());
        accept(node.until());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitModelRule(ModelRule node) {
        accept(node.target());
        accept(node.orderBy());
        accept(node.value());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitModelRules(ModelRules node) {
        accept(node.iteration());
        node.rules().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitMainModel(MainModel node) {
        node.partitions().forEach(this::accept);
        node.dimensions().forEach(this::accept);
        node.measures().forEach(this::accept);
        accept(node.rules());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitReferenceModel(ReferenceModel node) {
        accept(node.query());
        node.dimensions().forEach(this::accept);
        node.measures().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitModelClause(ModelClause node) {
        node.references().forEach(this::accept);
        accept(node.main());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellSelectorValue(CellSelector.Value node) {
        accept(node.value());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellSelectorCondition(CellSelector.Condition node) {
        accept(node.predicate());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitIsAnyPredicate(IsAnyPredicate node) {
        accept(node.dimension());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellForValues(CellFor.Values node) {
        accept(node.values());
        return defaultResult();
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public R visitCellForRange(CellFor.Range node) {
        accept(node.likePattern());
        accept(node.from());
        accept(node.to());
        accept(node.step());
        return defaultResult();
    }

    /**
     * Dispatches a node to its typed visitor method. Override this method to observe
     * nodes before typed dispatch and call {@code super.accept(n)} to continue the walk.
     * The walk passes {@code null} for absent optional children.
     *
     * @param n node to accept, or {@code null} if absent
     * @return visitor result or {@code null} for null input
     */
    protected R accept(Node n) {
        return n == null ? null : n.accept(this);
    }

    /**
     * Visits an ordered {@link StatementSequence}.
     *
     * @param sequence statement sequence being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitStatementSequence(StatementSequence sequence) {
        sequence.statements().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a dialect-neutral {@link InsertStatement}.
     *
     * @param statement insert statement being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitInsertStatement(InsertStatement statement) {
        accept(statement.table());
        statement.hints().forEach(this::accept);
        accept(statement.source());
        statement.conflictUpdateAssignments().forEach(this::accept);
        accept(statement.conflictUpdateWhere());
        accept(statement.result());
        return defaultResult();
    }

    /**
     * Visits a dialect-neutral {@link UpdateStatement}.
     *
     * @param statement update statement being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitUpdateStatement(UpdateStatement statement) {
        accept(statement.table());
        statement.hints().forEach(this::accept);
        statement.assignments().forEach(this::accept);
        statement.joins().forEach(this::accept);
        statement.from().forEach(this::accept);
        accept(statement.where());
        accept(statement.result());
        return defaultResult();
    }

    /**
     * Visits a dialect-neutral {@link DeleteStatement}.
     *
     * @param statement delete statement being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitDeleteStatement(DeleteStatement statement) {
        accept(statement.table());
        statement.hints().forEach(this::accept);
        statement.using().forEach(this::accept);
        statement.joins().forEach(this::accept);
        accept(statement.where());
        accept(statement.result());
        return defaultResult();
    }

    /**
     * Visits a dialect-neutral {@link MergeStatement}.
     *
     * @param statement merge statement being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeStatement(MergeStatement statement) {
        accept(statement.target());
        statement.hints().forEach(this::accept);
        accept(statement.source());
        accept(statement.on());
        accept(statement.topSpec());
        statement.clauses().forEach(this::accept);
        accept(statement.result());
        return defaultResult();
    }

    /**
     * Visits a {@link MergeClause}.
     *
     * @param clause merge clause being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeClause(MergeClause clause) {
        accept(clause.condition());
        accept(clause.action());
        return defaultResult();
    }

    /**
     * Visits a {@link MergeUpdateAction}.
     *
     * @param action merge-update action being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeUpdateAction(MergeUpdateAction action) {
        action.assignments().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link MergeDeleteAction}.
     *
     * @param action merge-delete action being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeDeleteAction(MergeDeleteAction action) {
        return defaultResult();
    }

    /**
     * Visits a {@link MergeDoNothingAction}.
     *
     * @param action merge-do-nothing action being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeDoNothingAction(MergeDoNothingAction action) {
        return defaultResult();
    }

    /**
     * Visits a {@link MergeInsertAction}.
     *
     * @param action merge-insert action being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitMergeInsertAction(MergeInsertAction action) {
        accept(action.values());
        return defaultResult();
    }

    /**
     * Visits a SQL Server DML {@link ResultClause}.
     *
     * @param clause result clause being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitResultClause(ResultClause clause) {
        clause.items().forEach(this::accept);
        accept(clause.target());
        return defaultResult();
    }

    /**
     * Visits an expression-based result item.
     * <p>
     * This item represents a returned expression optionally aliased with an identifier.
     * Examples:
     * <pre>
     * RETURNING id
     * RETURNING upper(name) AS normalized
     * OUTPUT INSERTED.id
     * </pre>
     *
     * @param i expression result item
     * @return visitor result
     */
    @Override
    public R visitExprResultItem(ExprResultItem i) {
        accept(i.expr());
        return defaultResult();
    }

    /**
     * Visits a qualified star result item.
     * <p>
     * Represents returning all columns from a qualified row source.
     * Examples:
     * <pre>
     * RETURNING t.*
     * </pre>
     *
     * @param i qualified star result item
     * @return visitor result
     */
    @Override
    public R visitQualifiedStarResultItem(QualifiedStarResultItem i) {
        return defaultResult();
    }

    /**
     * Visits a SQL Server output star result item.
     * <p>
     * Represents returning all columns from a SQL Server pseudo-row source.
     * Examples:
     * <pre>
     * OUTPUT INSERTED.*
     * OUTPUT DELETED.*
     * </pre>
     *
     * @param i output-star result item
     * @return visitor result
     */
    @Override
    public R visitOutputStarResultItem(OutputStarResultItem i) {
        return defaultResult();
    }

    /**
     * Visits a star result item.
     * <p>
     * Represents returning all columns of the affected row.
     * Examples:
     * <pre>
     * RETURNING *
     * OUTPUT *
     * </pre>
     *
     * @param i star result item
     * @return visitor result
     */
    @Override
    public R visitStarResultItem(StarResultItem i) {
        return defaultResult();
    }

    /**
     * Visits a SQL Server {@link RelationResultTarget} target.
     *
     * @param target relation result target being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitRelationResultTarget(RelationResultTarget target) {
        accept(target.target());
        return defaultResult();
    }

    /**
     * Visits a variable DML result target.
     *
     * @param target variable result target being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitVariableResultTarget(VariableResultTarget target) {
        target.variables().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a single {@link Assignment}.
     *
     * @param assignment assignment being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitAssignment(Assignment assignment) {
        accept(assignment.value());
        return defaultResult();
    }

    /**
     * Visits a {@link CaseExpr} node representing a {@code CASE WHEN ... THEN ... END} expression.
     *
     * @param c the case expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitCaseExpr(CaseExpr c) {
        c.whens().forEach(this::accept);
        accept(c.elseExpr());
        return defaultResult();
    }

    /**
     * Visits a {@link ColumnExpr} node referencing a table column.
     *
     * @param c the column expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitColumnExpr(ColumnExpr c) {
        return defaultResult();
    }

    /**
     * Visits a SQL Server {@link OutputColumnExpr}.
     *
     * @param c the result column expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitOutputColumnExpr(OutputColumnExpr c) {
        return defaultResult();
    }

    /**
     * Visits a {@link FunctionExpr.Arg} node representing a single argument of a function call.
     *
     * @param a the function argument
     * @return a result produced by the visitor
     */
    @Override
    public R visitFunctionArgExpr(FunctionExpr.Arg a) {
        if (a instanceof FunctionExpr.Arg.ExprArg e) {
            accept(e.expr());
        }
        return defaultResult();
    }

    /**
     * Visits a {@link FunctionExpr} node representing a function call.
     *
     * @param f the function expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitFunctionExpr(FunctionExpr f) {
        f.args().forEach(this::accept);
        accept(f.orderBy());
        accept(f.withinGroup());
        accept(f.filter());
        accept(f.over());
        return defaultResult();
    }

    /**
     * Visits a {@link SequenceValueExpr} leaf node.
     *
     * @param expr sequence value expression being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitSequenceValueExpr(SequenceValueExpr expr) {
        return defaultResult();
    }

    /**
     * Visits a {@link PriorExpr} node and its wrapped expression.
     *
     * @param expr prior expression being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitPriorExpr(PriorExpr expr) {
        accept(expr.expr());
        return defaultResult();
    }

    /**
     * Visits an {@link AnonymousParamExpr}, representing an anonymous positional
     * parameter such as {@code ?}.
     *
     * @param p the anonymous parameter expression
     * @return the result of the visit
     */
    public R visitAnonymousParamExpr(AnonymousParamExpr p) {
        return defaultResult();
    }

    /**
     * Visits a {@link NamedParamExpr}, representing a parameter identified by a
     * canonical name such as {@code :id} or {@code @tenant}.
     *
     * @param p the named parameter expression
     * @return the result of the visit
     */
    public R visitNamedParamExpr(NamedParamExpr p) {
        return defaultResult();
    }

    /**
     * Visits an {@link OrdinalParamExpr}, representing a positional parameter
     * with an explicit index such as {@code $1} or {@code ?2}.
     *
     * @param p the ordinal parameter expression
     * @return the result of the visit
     */
    public R visitOrdinalParamExpr(OrdinalParamExpr p) {
        return defaultResult();
    }

    /**
     * Visits a {@link LiteralExpr} node representing a literal value.
     *
     * @param l the literal expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitLiteralExpr(LiteralExpr l) {
        return defaultResult();
    }

    /**
     * Visits a {@link DateLiteralExpr} node representing a {@code DATE '...'} literal.
     *
     * @param l the date literal expression
     * @return the result of the visit
     */
    @Override
    public R visitDateLiteralExpr(DateLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link TimeLiteralExpr} node representing a {@code TIME '...'} literal.
     *
     * @param l the time literal expression
     * @return the result of the visit
     */
    @Override
    public R visitTimeLiteralExpr(TimeLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link TimestampLiteralExpr} node representing a {@code TIMESTAMP '...'} literal.
     *
     * @param l the timestamp literal expression
     * @return the result of the visit
     */
    @Override
    public R visitTimestampLiteralExpr(TimestampLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits an {@link IntervalLiteralExpr} node representing an {@code INTERVAL '...'} literal.
     *
     * @param l the interval literal expression
     * @return the result of the visit
     */
    @Override
    public R visitIntervalLiteralExpr(IntervalLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link BitStringLiteralExpr} node representing a bit string literal.
     *
     * @param l the bit string literal expression
     * @return the result of the visit
     */
    @Override
    public R visitBitStringLiteralExpr(BitStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link HexStringLiteralExpr} node representing a hex string literal.
     *
     * @param l the hex string literal expression
     * @return the result of the visit
     */
    @Override
    public R visitHexStringLiteralExpr(HexStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link EscapeStringLiteralExpr} node representing a PostgreSQL escape string literal.
     *
     * @param l the escape string literal expression
     * @return the result of the visit
     */
    @Override
    public R visitEscapeStringLiteralExpr(EscapeStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link DollarStringLiteralExpr} node representing a PostgreSQL dollar-quoted string literal.
     *
     * @param l the dollar-quoted string literal expression
     * @return the result of the visit
     */
    @Override
    public R visitDollarStringLiteralExpr(DollarStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link QueryExpr} node representing a scalar subquery
     * used as an expression.
     *
     * @param v the query expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitQueryExpr(QueryExpr v) {
        accept(v.subquery());
        return defaultResult();
    }

    /**
     * Visits a {@link RowExpr} node representing a row value constructor
     * such as {@code (a, b, c)}.
     *
     * @param v the row expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitRowExpr(RowExpr v) {
        v.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link RowListExpr} node representing a list of row expressions,
     * for example {@code ((1,2),(3,4))} used in {@code IN} predicates or value sets.
     *
     * @param v the row list expression
     * @return a result produced by the visitor
     */
    @Override
    public R visitRowListExpr(RowListExpr v) {
        v.rows().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a base {@link Table} reference.
     *
     * @param t the table being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitTable(Table t) {
        t.hints().forEach(this::accept);
        accept(t.version());
        accept(t.partitionSpec());
        return defaultResult();
    }

    @Override
    public R visitStatementHint(StatementHint hint) {
        hint.args().forEach(this::accept);
        return defaultResult();
    }

    @Override
    public R visitTableHint(TableHint hint) {
        hint.args().forEach(this::accept);
        return defaultResult();
    }

    @Override
    public R visitIdentifierHintArg(IdentifierHintArg arg) {
        return defaultResult();
    }

    @Override
    public R visitQualifiedNameHintArg(QualifiedNameHintArg arg) {
        return defaultResult();
    }

    @Override
    public R visitExpressionHintArg(ExpressionHintArg arg) {
        accept(arg.value());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitGroupedHintArg(GroupedHintArg arg) {
        arg.args().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link QueryTable}, representing a derived table
     * or subquery used in the {@code FROM} clause.
     *
     * @param t the query table being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitQueryTable(QueryTable t) {
        accept(t.query());
        return defaultResult();
    }

    /**
     * Visits a {@link ValuesTable}, representing an inline {@code VALUES} construct.
     *
     * @param t the values table being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitValuesTable(ValuesTable t) {
        accept(t.values());
        return defaultResult();
    }

    /**
     * Visits a {@link FunctionTable}, representing function call.
     *
     * @param t the function table being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitFunctionTable(FunctionTable t) {
        accept(t.function());
        return defaultResult();
    }

    /**
     * Visits a {@link JsonTable}.
     *
     * @param t JSON table reference
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableRef(JsonTable t) {
        accept(t.json());
        t.columns().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a table-variable reference.
     *
     * @param t the table-variable reference being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitVariableTable(VariableTable t) {
        return defaultResult();
    }

    /**
     * Visits a scalar JSON table column.
     *
     * @param column scalar JSON table column
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableScalarColumn(JsonTableScalarColumn column) {
        accept(column.type());
        accept(column.onEmpty());
        accept(column.onError());
        return defaultResult();
    }

    /**
     * Visits an ordinality JSON table column.
     *
     * @param column ordinality JSON table column
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableOrdinalityColumn(JsonTableOrdinalityColumn column) {
        return defaultResult();
    }

    /**
     * Visits an existence-test JSON table column.
     *
     * @param column existence-test JSON table column
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableExistsColumn(JsonTableExistsColumn column) {
        accept(column.type());
        accept(column.onError());
        return defaultResult();
    }

    /**
     * Visits a nested-path JSON table column group.
     *
     * @param column nested-path JSON table column group
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableNestedPathColumn(JsonTableNestedPathColumn column) {
        column.columns().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a JSON table behavior.
     *
     * @param behavior JSON table behavior
     * @return a result produced by the visitor
     */
    @Override
    public R visitJsonTableBehavior(JsonTableBehavior behavior) {
        accept(behavior.defaultExpression());
        return defaultResult();
    }

    /**
     * Visits a pattern-recognition relation and all semantic children.
     *
     * @param table relation being visited
     * @return visitor result
     */
    @Override
    public R visitPatternRecognitionTable(PatternRecognitionTable table) {
        accept(table.source());
        accept(table.partitionBy());
        accept(table.orderBy());
        table.measures().forEach(this::accept);
        accept(table.rowsPerMatch());
        accept(table.afterMatchSkip());
        accept(table.pattern());
        table.subsets().forEach(this::accept);
        table.definitions().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternMeasure(PatternMeasure measure) {
        accept(measure.expression());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternDefinition(PatternDefinition definition) {
        accept(definition.condition());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternSubset(PatternSubset subset) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitRowsPerMatch(RowsPerMatch rowsPerMatch) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitAfterMatchSkip(AfterMatchSkip afterMatchSkip) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternVariable(MatchPattern.Variable pattern) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternSequence(MatchPattern.Sequence pattern) {
        pattern.elements().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternAlternation(MatchPattern.Alternation pattern) {
        pattern.alternatives().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternPermutation(MatchPattern.Permutation pattern) {
        pattern.elements().forEach(this::accept);
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternAnchor(MatchPattern.Anchor pattern) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitEmptyPattern(MatchPattern.Empty pattern) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternExclusion(MatchPattern.Exclusion pattern) {
        accept(pattern.pattern());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitQuantifiedPattern(MatchPattern.Quantified pattern) {
        accept(pattern.pattern());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternColumnExpr(PatternColumnExpr expression) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitClassifierExpr(ClassifierExpr expression) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitMatchNumberExpr(MatchNumberExpr expression) {
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternNavigationExpr(PatternNavigationExpr expression) {
        accept(expression.expression());
        accept(expression.offset());
        return defaultResult();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public R visitPatternEvaluationExpr(PatternEvaluationExpr expression) {
        accept(expression.expression());
        return defaultResult();
    }

    /**
     * Visits a {@link PivotTable}.
     *
     * @param t pivot table reference
     * @return a result produced by the visitor
     */
    @Override
    public R visitPivotTable(PivotTable t) {
        accept(t.source());
        t.measures().forEach(this::accept);
        accept(t.forExpression());
        t.values().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link SampledTable}.
     *
     * @param t sampled table
     * @return a result produced by the visitor
     */
    @Override
    public R visitSampledTable(SampledTable t) {
        accept(t.source());
        accept(t.sampleSpec());
        return defaultResult();
    }

    /**
     * Visits an {@link UnpivotTable}.
     *
     * @param t unpivot table reference
     * @return a result produced by the visitor
     */
    @Override
    public R visitUnpivotTable(UnpivotTable t) {
        accept(t.source());
        t.inputs().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link PivotMeasure}.
     *
     * @param measure pivot measure
     * @return a result produced by the visitor
     */
    @Override
    public R visitPivotMeasure(PivotMeasure measure) {
        accept(measure.aggregateFunction());
        return defaultResult();
    }

    /**
     * Visits a {@link PivotValue}.
     *
     * @param value pivot value
     * @return a result produced by the visitor
     */
    @Override
    public R visitPivotValue(PivotValue value) {
        accept(value.value());
        return defaultResult();
    }

    /**
     * Visits an {@link UnpivotInput}.
     *
     * @param input unpivot input
     * @return a result produced by the visitor
     */
    @Override
    public R visitUnpivotInput(UnpivotInput input) {
        accept(input.label());
        return defaultResult();
    }

    /**
     * Visits an {@link OnJoin}, a join with an {@code ON} predicate and a specific join kind
     * (INNER, LEFT, RIGHT, or FULL).
     *
     * @param j the join being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitOnJoin(OnJoin j) {
        accept(j.right());
        accept(j.on());
        return defaultResult();
    }

    /**
     * Visits a {@link CrossJoin}, representing a {@code CROSS JOIN} between two sources.
     *
     * @param j the cross join being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitCrossJoin(CrossJoin j) {
        accept(j.right());
        return defaultResult();
    }

    /**
     * Visits a {@link NaturalJoin}, representing a {@code NATURAL JOIN}.
     *
     * @param j the natural join being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitNaturalJoin(NaturalJoin j) {
        accept(j.right());
        return defaultResult();
    }

    /**
     * Visits a {@link UsingJoin}, representing a join with a {@code USING(...)} clause.
     *
     * @param j the using join being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitUsingJoin(UsingJoin j) {
        accept(j.right());
        return defaultResult();
    }

    /**
     * Visits an {@link AnyAllPredicate}, representing
     * {@code <expr> = ANY(<source>)} or {@code <expr> > ALL(<source>)} constructs.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitAnyAllPredicate(AnyAllPredicate p) {
        accept(p.lhs());
        accept(p.source());
        return defaultResult();
    }

    /**
     * Visits a {@link BetweenPredicate}, representing a {@code BETWEEN} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitBetweenPredicate(BetweenPredicate p) {
        accept(p.value());
        accept(p.lower());
        accept(p.upper());
        return defaultResult();
    }

    /**
     * Visits a {@link ComparisonPredicate}, representing a comparison operator such as
     * {@code =}, {@code <>}, {@code <}, {@code >}, {@code <=}, or {@code >=}.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitComparisonPredicate(ComparisonPredicate p) {
        accept(p.lhs());
        accept(p.rhs());
        return defaultResult();
    }

    /**
     * Visits an {@link ExistsPredicate}, representing an {@code EXISTS(subquery)} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitExistsPredicate(ExistsPredicate p) {
        accept(p.subquery());
        return defaultResult();
    }

    /**
     * Visits an {@link IsNullPredicate}, representing an {@code IS [NOT] NULL} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitIsNullPredicate(IsNullPredicate p) {
        accept(p.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link LikePredicate}, representing a {@code LIKE} or {@code NOT LIKE} pattern match.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitLikePredicate(LikePredicate p) {
        accept(p.value());
        accept(p.pattern());
        accept(p.escape());
        return defaultResult();
    }

    /**
     * Visits a {@link NotPredicate}, representing logical negation ({@code NOT ...}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitNotPredicate(NotPredicate p) {
        accept(p.inner());
        return defaultResult();
    }

    /**
     * Visits a {@link UnaryPredicate}, representing a single-operand predicate such as
     * {@code EXISTS}, {@code IS NULL}, or other unary forms.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitUnaryPredicate(UnaryPredicate p) {
        accept(p.expr());
        return defaultResult();
    }

    /**
     * Visits an {@link InPredicate}, representing an {@code IN(...)} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitInPredicate(InPredicate p) {
        accept(p.lhs());
        accept(p.rhs());
        return defaultResult();
    }

    /**
     * Visits an {@link AndPredicate}, representing a logical conjunction ({@code AND}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitAndPredicate(AndPredicate p) {
        accept(p.lhs());
        accept(p.rhs());
        return defaultResult();
    }

    /**
     * Visits an {@link OrPredicate}, representing a logical disjunction ({@code OR}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitOrPredicate(OrPredicate p) {
        accept(p.lhs());
        accept(p.rhs());
        return defaultResult();
    }

    /**
     * Visits an {@link ExprSelectItem}, representing a standard
     * projected expression, possibly with an alias.
     * Example: {@code LOWER(u.name) AS username}
     *
     * @param i the expression select item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitExprSelectItem(ExprSelectItem i) {
        accept(i.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link StarSelectItem}, representing an unqualified
     * {@code *} projection.
     * Example: {@code SELECT * FROM users}
     *
     * @param i the star select item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitStarSelectItem(StarSelectItem i) {
        return defaultResult();
    }

    /**
     * Visits a {@link QualifiedStarSelectItem}, representing a
     * qualified {@code table.*} projection.
     * Example: {@code SELECT u.* FROM users u}
     *
     * @param i the qualified star select item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitQualifiedStarSelectItem(QualifiedStarSelectItem i) {
        return defaultResult();
    }

    /**
     * Visits an entire {@link GroupBy} clause.
     * <p>
     * Typical implementations will iterate over the contained
     * {@link GroupItem} elements and may apply dialect-specific
     * normalization or validation.
     * </p>
     *
     * @param g the {@code GROUP BY} node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitGroupBy(GroupBy g) {
        g.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a simple {@link GroupItem.SimpleGroupItem}, representing an individual
     * grouping expression within a {@code GROUP BY} clause.
     *
     * @param i the grouping item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitSimpleGroupItem(GroupItem.SimpleGroupItem i) {
        accept(i.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link GroupItem.GroupingSets} node.
     *
     * @param i the grouping sets node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitGroupingSets(GroupItem.GroupingSets i) {
        i.sets().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link GroupItem.GroupingSet} node.
     *
     * @param i the grouping set node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitGroupingSet(GroupItem.GroupingSet i) {
        i.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link GroupItem.Rollup} node.
     *
     * @param i the rollup node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitRollup(GroupItem.Rollup i) {
        i.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link GroupItem.Cube} node.
     *
     * @param i the cube node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitCube(GroupItem.Cube i) {
        i.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits an entire {@link OrderBy} clause.
     * <p>
     * Implementations typically traverse its {@link OrderItem} elements
     * and may apply formatting, validation, or ordering transformations.
     * </p>
     *
     * @param o the {@code ORDER BY} node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitOrderBy(OrderBy o) {
        o.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a single {@link OrderItem}, representing one
     * ordering expression (expr.g. {@code col DESC NULLS LAST})
     * within an {@code ORDER BY} clause.
     *
     * @param i the order item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitOrderItem(OrderItem i) {
        accept(i.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link LimitOffset} node that represents the
     * pagination segment of a SQL query.
     *
     * @param l the pagination node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public R visitLimitOffset(LimitOffset l) {
        accept(l.limit());
        accept(l.offset());
        return defaultResult();
    }

    /**
     * Visits a {@link TopSpec}.
     *
     * @param t the top specification being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitTopSpec(TopSpec t) {
        accept(t.count());
        return defaultResult();
    }

    /**
     * Visits a {@link CompositeQuery}, representing a set operation such as
     * {@code UNION}, {@code INTERSECT}, or {@code EXCEPT}.
     *
     * @param q the composite query being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitCompositeQuery(CompositeQuery q) {
        q.terms().forEach(this::accept);
        accept(q.orderBy());
        accept(q.limitOffset());
        return defaultResult();
    }

    /**
     * Visits a {@link WithQuery}, representing a common table expression (CTE)
     * introduced with the {@code WITH} clause.
     *
     * @param q the with query being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitWithQuery(WithQuery q) {
        q.ctes().forEach(this::accept);
        accept(q.body());
        return defaultResult();
    }

    /**
     * Visits a simple {@link SelectQuery}, the basic {@code SELECT ... FROM ...} form.
     *
     * @param q the select query being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitSelectQuery(SelectQuery q) {
        q.items().forEach(this::accept);
        q.hints().forEach(this::accept);
        accept(q.distinct());
        accept(q.topSpec());
        accept(q.from());
        q.joins().forEach(this::accept);
        accept(q.where());
        accept(q.hierarchical());
        accept(q.groupBy());
        accept(q.having());
        accept(q.model());
        q.windows().forEach(this::accept);
        accept(q.orderBy());
        accept(q.limitOffset());
        accept(q.lockFor());
        return defaultResult();
    }

    /**
     * Visits a hierarchical query clause and its predicates/order clause.
     *
     * @param clause hierarchical query clause being visited
     * @return a result produced by the visitor
     */
    @Override
    public R visitHierarchicalQueryClause(HierarchicalQueryClause clause) {
        accept(clause.startWith());
        accept(clause.connectBy());
        accept(clause.orderSiblingsBy());
        return defaultResult();
    }

    /**
     * Visits a single {@link WhenThen} clause within a {@link io.sqm.core.Expression}
     * such as a {@code CASE WHEN ... THEN ...} construct.
     *
     * @param w the {@link WhenThen} clause being visited
     * @return a result specific to the visitor implementation
     */
    @Override
    public R visitWhenThen(WhenThen w) {
        accept(w.when());
        accept(w.then());
        return defaultResult();
    }

    /**
     * Visits a {@link CteDef} (Common Table Expression definition) node used in
     * {@code WITH} queries to define reusable subqueries.
     *
     * @param c the CTE definition being visited
     * @return a result specific to the visitor implementation
     */
    @Override
    public R visitCte(CteDef c) {
        accept(c.body());
        return defaultResult();
    }

    /**
     * Visits a {@link WindowDef} node representing a named window defined in the
     * {@code WINDOW} clause of a {@code SELECT} statement.
     * <p>Example SQL:</p>
     * <pre>
     * SELECT RANK() OVER w FROM employees
     * WINDOW w AS (PARTITION BY dept ORDER BY salary DESC)
     * </pre>
     *
     * @param w the window definition
     * @return a result of type {@code R}
     */
    @Override
    public R visitWindowDef(WindowDef w) {
        // WINDOW w AS ( <OverSpec.Def> )
        accept(w.spec());                  // dive into OverSpec.Def
        return defaultResult();
    }

    /**
     * Visits an {@link OverSpec.Ref} node representing a reference to a named window,
     * as in {@code OVER w}.
     * <p>Example SQL:</p>
     * <pre>
     * RANK() OVER w
     * </pre>
     *
     * @param r the {@code OVER} reference
     * @return a result of type {@code R}
     */
    @Override
    public R visitOverRef(OverSpec.Ref r) {
        return defaultResult();
    }

    /**
     * Visits an {@link OverSpec.Def} node representing an inline {@code OVER(...)}
     * specification attached to a window function.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (PARTITION BY dept ORDER BY ts)
     * </pre>
     *
     * @param d the {@code OVER} specification
     * @return a result of type {@code R}
     */
    @Override
    public R visitOverDef(OverSpec.Def d) {
        accept(d.partitionBy());
        accept(d.orderBy());
        accept(d.frame());
        return defaultResult();
    }

    /**
     * Visits an {@link PartitionBy} node representing a {@code PARTITION BY}
     * specification attached to a window function.
     * <p>Example SQL:</p>
     * <pre>
     * SUM(amount) OVER (PARTITION BY dept ORDER BY ts)
     * </pre>
     *
     * @param p the {@code PARTITION BY} specification
     * @return a result of type {@code R}
     */
    @Override
    public R visitPartitionBy(PartitionBy p) {
        p.items().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link FrameSpec.Single} node representing a single-bound
     * window frame, such as {@code ROWS 5 PRECEDING} or {@code RANGE UNBOUNDED PRECEDING}.
     *
     * @param f the single-bound frame specification
     * @return a result of type {@code R}
     */
    @Override
    public R visitFrameSingle(FrameSpec.Single f) {
        accept(f.bound());
        return defaultResult();
    }

    /**
     * Visits a {@link FrameSpec.Between} node representing a bounded window
     * frame defined with {@code BETWEEN ... AND ...}, such as:
     * {@code ROWS BETWEEN 2 PRECEDING AND CURRENT ROW}.
     *
     * @param f the between-bound frame specification
     * @return a result of type {@code R}
     */
    @Override
    public R visitFrameBetween(FrameSpec.Between f) {
        accept(f.start());
        accept(f.end());
        return defaultResult();
    }

    /**
     * Visits a {@link BoundSpec.UnboundedPreceding} node representing the
     * {@code UNBOUNDED PRECEDING} frame boundary.
     *
     * @param b the frame boundary
     * @return a result of type {@code R}
     */
    @Override
    public R visitBoundUnboundedPreceding(BoundSpec.UnboundedPreceding b) {
        return defaultResult();
    }

    /**
     * Visits a {@link BoundSpec.Preceding} node representing a frame boundary
     * defined as {@code n PRECEDING}, where {@code n} is typically a numeric expression.
     *
     * @param b the frame boundary
     * @return a result of type {@code R}
     */
    @Override
    public R visitBoundPreceding(BoundSpec.Preceding b) {
        accept(b.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link BoundSpec.CurrentRow} node representing the
     * {@code CURRENT ROW} frame boundary.
     *
     * @param b the frame boundary
     * @return a result of type {@code R}
     */
    @Override
    public R visitBoundCurrentRow(BoundSpec.CurrentRow b) {
        return defaultResult();
    }

    /**
     * Visits a {@link BoundSpec.Following} node representing a frame boundary
     * defined as {@code n FOLLOWING}, where {@code n} is typically a numeric expression.
     *
     * @param b the frame boundary
     * @return a result of type {@code R}
     */
    @Override
    public R visitBoundFollowing(BoundSpec.Following b) {
        accept(b.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link BoundSpec.UnboundedFollowing} node representing the
     * {@code UNBOUNDED FOLLOWING} frame boundary.
     *
     * @param b the frame boundary
     * @return a result of type {@code R}
     */
    @Override
    public R visitBoundUnboundedFollowing(BoundSpec.UnboundedFollowing b) {
        return defaultResult();
    }

    /**
     * Recursively visits an {@link AddArithmeticExpr} node by first visiting
     * its left-hand side and right-hand side operands, and then returning the
     * default visitor result.
     *
     * <p>This method provides a standard depth-first traversal for addition
     * expressions. Subclasses may override this method to implement specialized
     * behavior but should generally invoke {@code accept()} on the operands to
     * ensure full traversal.</p>
     *
     * @param expr the addition expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitAddArithmeticExpr(AddArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }

    /**
     * Recursively visits a {@link SubArithmeticExpr} node by first visiting
     * its left-hand side and right-hand side operands, and then returning the
     * default visitor result.
     *
     * @param expr the subtraction expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitSubArithmeticExpr(SubArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }

    /**
     * Recursively visits a {@link MulArithmeticExpr} node by first visiting
     * its left-hand side and right-hand side operands, and then returning the
     * default visitor result.
     *
     * @param expr the multiplication expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitMulArithmeticExpr(MulArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }

    /**
     * Recursively visits a {@link DivArithmeticExpr} node by first visiting
     * its left-hand side and right-hand side operands, and then returning the
     * default visitor result.
     *
     * @param expr the division expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitDivArithmeticExpr(DivArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }

    /**
     * Recursively visits a {@link ModArithmeticExpr} node by first visiting
     * its left-hand side and right-hand side operands, and then returning the
     * default visitor result.
     *
     * @param expr the modulo expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitModArithmeticExpr(ModArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }

    /**
     * Recursively visits a {@link NegativeArithmeticExpr} node by first visiting
     * the negated operand, and then returning the default visitor result.
     *
     * @param expr the negation expression to visit, never {@code null}
     * @return the value returned by {@link #defaultResult()}
     */
    @Override
    public R visitNegativeArithmeticExpr(NegativeArithmeticExpr expr) {
        accept(expr.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link DistinctSpec} instance.
     *
     * @param spec DISTINCT specification to visit
     * @return visitor-specific result
     */
    @Override
    public R visitDistinctSpec(DistinctSpec spec) {
        return defaultResult();
    }

    /**
     * Visits a {@link BinaryOperatorExpr}.
     * <p>
     * The visitor is applied recursively to both the left and right operand expressions.
     * No transformation is performed by this method; it is intended for traversal,
     * analysis, or validation purposes.
     * <p>
     * Subclasses may override this method to implement operator-specific behavior
     * (for example, collecting operators or validating operand structure).
     *
     * @param expr binary operator expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitBinaryOperatorExpr(BinaryOperatorExpr expr) {
        accept(expr.left());
        accept(expr.right());
        return defaultResult();
    }

    /**
     * Visits a {@link UnaryOperatorExpr}.
     * <p>
     * The visitor is applied recursively to the operand expression.
     * No transformation is performed by this method; it is intended for traversal,
     * analysis, or validation purposes.
     * <p>
     * Subclasses may override this method to implement operator-specific behavior.
     *
     * @param expr unary operator expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitUnaryOperatorExpr(UnaryOperatorExpr expr) {
        accept(expr.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link CastExpr}.
     * <p>
     * The visitor is applied recursively to the operand expression.
     * No transformation is performed by this method; it is intended for traversal,
     * analysis, or validation purposes.
     * <p>
     * Subclasses may override this method to implement type-specific behavior
     * (for example, collecting cast targets or validating type usage).
     *
     * @param expr cast expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitCastExpr(CastExpr expr) {
        accept(expr.expr());
        return defaultResult();
    }

    /**
     * Visits a {@link ConcatExpr}.
     * <p>
     * The visitor is applied recursively to each concatenated expression.
     *
     * @param expr concatenation expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitConcatExpr(ConcatExpr expr) {
        expr.args().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link CollateExpr}.
     * <p>
     * The visitor is applied recursively to the operand expression.
     *
     * @param expr collate expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitCollateExpr(CollateExpr expr) {
        accept(expr.expr());
        return defaultResult();
    }

    /**
     * Visits an {@link AtTimeZoneExpr}.
     * <p>
     * This represents an {@code <expr> AT TIME ZONE <timezone>} expression
     * used for timezone conversion of timestamp values.
     * <p>
     * The visitor is applied recursively to both the timestamp and timezone expressions.
     *
     * @param expr AT TIME ZONE expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitAtTimeZoneExpr(AtTimeZoneExpr expr) {
        accept(expr.timestamp());
        accept(expr.timezone());
        return defaultResult();
    }

    /**
     * Visits an {@link ArrayExpr}.
     * <p>
     * The visitor is applied recursively to each array element expression.
     * No transformation is performed by this method; it is intended for traversal,
     * analysis, or validation purposes.
     * <p>
     * Subclasses may override this method to implement array-specific behavior
     * (for example, checking element constraints or collecting statistics).
     *
     * @param expr array constructor expression being visited
     * @return the visitor result produced by {@link #defaultResult()}
     */
    @Override
    public R visitArrayExpr(ArrayExpr expr) {
        expr.elements().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits an {@link ArraySubscriptExpr}.
     *
     * <p>This method is invoked for expressions that access an element of an array
     * using subscript syntax, such as {@code arr[1]}.</p>
     *
     * <p>Chained subscripts like {@code arr[1][2]} are represented as nested
     * {@link ArraySubscriptExpr} nodes and will result in multiple visits,
     * starting from the outermost expression.</p>
     *
     * <p>This visitor method is purely structural and does not imply any
     * semantic validation, such as index bounds or array dimensionality.
     * Such checks are dialect- or engine-specific and must be handled separately.</p>
     *
     * @param expr the array subscript expression being visited
     * @return the result of visiting the expression
     */
    @Override
    public R visitArraySubscriptExpr(ArraySubscriptExpr expr) {
        accept(expr.base());
        accept(expr.index());
        return defaultResult();
    }

    /**
     * Visits an {@link ArraySliceExpr}.
     *
     * <p>This method is invoked for expressions that slice an array value using
     * syntax like {@code arr[2:5]}.</p>
     *
     * <p>Bounds may be omitted, for example {@code arr[:5]} or {@code arr[2:]}.
     * The meaning of omitted bounds is dialect-specific and is not validated here.</p>
     *
     * @param expr the array slice expression being visited
     * @return the result of visiting the expression
     */
    @Override
    public R visitArraySliceExpr(ArraySliceExpr expr) {
        accept(expr.base());
        accept(expr.from().orElse(null));
        accept(expr.to().orElse(null));
        return defaultResult();
    }

    /**
     * Visits a {@link TypeName} node.
     *
     * <p>The default implementation does not transform the type name itself,
     * but ensures that all modifier expressions (for example in
     * {@code varchar(10)} or {@code numeric(10,2)}) are visited so that
     * standard expression-level transformations (such as literal parameterization)
     * can be applied.</p>
     *
     * <p>Name tokens, array dimensions, and time zone clauses are treated as
     * syntactic elements and are therefore not traversed.</p>
     *
     * @param typeName the type name node
     * @return the default visitor result
     */
    @Override
    public R visitTypeName(TypeName typeName) {
        typeName.modifiers().forEach(this::accept);
        return defaultResult();
    }

    /**
     * Visits a {@link RegexPredicate}.
     *
     * <p>Implementations are responsible for selecting the appropriate
     * dialect-specific regular expression matching operator based on the
     * predicate's {@link RegexMode} and negation flag.</p>
     *
     * @param p the regex predicate being visited
     * @return the result of visiting the predicate
     */
    @Override
    public R visitRegexPredicate(RegexPredicate p) {
        accept(p.value());
        accept(p.pattern());
        return defaultResult();
    }

    /**
     * Visits an IS DISTINCT FROM / IS NOT DISTINCT FROM predicate.
     *
     * @param p the predicate node (must not be null).
     * @return the result produced by the visitor.
     */
    @Override
    public R visitIsDistinctFromPredicate(IsDistinctFromPredicate p) {
        accept(p.lhs());
        accept(p.rhs());
        return defaultResult();
    }

    /**
     * Visits a {@link Lateral}.
     * <p>
     * A lateral FROM item is evaluated with access to columns of preceding
     * FROM items in the same FROM clause. This enables correlated subqueries
     * and other FROM items whose evaluation depends on earlier sources.
     * <p>
     * Visitors typically use this hook to apply dialect-specific behavior,
     * such as rendering a keyword, validating support, or transforming the
     * wrapped {@link FromItem}.
     *
     * @param i the lateral FROM item
     * @return the visitor result
     */
    @Override
    public R visitLateral(Lateral i) {
        accept(i.inner());
        return defaultResult();
    }

    /**
     * Visits a {@link TableVersionSpec}.
     *
     * @param spec table version selector
     * @return a result produced by the visitor
     */
    @Override
    public R visitTableVersionSpec(TableVersionSpec spec) {
        accept(spec.value());
        accept(spec.start());
        accept(spec.end());
        return defaultResult();
    }

    /**
     * Visits a {@link TablePartitionSpec}.
     *
     * @param spec table partition specification
     * @return a result produced by the visitor
     */
    @Override
    public R visitTablePartitionSpec(TablePartitionSpec spec) {
        return defaultResult();
    }

    /**
     * Visits a {@link TableSampleSpec}.
     *
     * @param sample table sample
     * @return a result produced by the visitor
     */
    @Override
    public R visitTableSampleSpec(TableSampleSpec sample) {
        accept(sample.amount());
        accept(sample.repeatableSeed());
        return defaultResult();
    }

    /**
     * Visits a SELECT locking clause.
     *
     * @param clause locking clause node
     * @return result produced by the visitor
     */
    @Override
    public R visitLockingClause(LockingClause clause) {
        accept(clause.waitSeconds());
        return defaultResult();
    }

    /**
     * Visits a {@link PowerArithmeticExpr} node.
     * <p>
     * Represents PostgreSQL exponentiation using the {@code ^} operator.
     * The operator has higher precedence than multiplicative and additive
     * arithmetic operators.
     *
     * @param expr the exponentiation expression to visit
     * @return a result defined by the visitor implementation
     */
    @Override
    public R visitPowerArithmeticExpr(PowerArithmeticExpr expr) {
        accept(expr.lhs());
        accept(expr.rhs());
        return defaultResult();
    }
}
