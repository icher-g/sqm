package io.sqm.core.transform;

import io.sqm.core.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An abstract class providing default implementation for recursive transformation.
 * Derived class can override only relevant methods and don't need to implement transformation of all nodes.
 */
public abstract class RecursiveNodeTransformer implements NodeTransformer {

    /**
     * Creates a recursive node transformer.
     */
    protected RecursiveNodeTransformer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitModelColumn(ModelColumn node) {
        var expression = apply(node.expression());
        return expression == node.expression()
            ? node
            : ModelColumn.of(expression, node.name());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellRefExpr(CellRefExpr node) {
        List<CellSelector> selectors = new ArrayList<>();
        boolean selectorsChanged = apply(node.selectors(), selectors);
        return !selectorsChanged
            ? node
            : CellRefExpr.of(node.model(), node.measure(), selectors);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellTarget(CellTarget node) {
        List<CellAddress> addresses = new ArrayList<>();
        boolean addressesChanged = apply(node.addresses(), addresses);
        return !addressesChanged
            ? node
            : CellTarget.of(node.measure(), addresses);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitModelAggregateExpr(ModelAggregateExpr node) {
        var aggregate = apply(node.aggregate());
        List<CellSelector> selectors = new ArrayList<>();
        boolean selectorsChanged = apply(node.selectors(), selectors);
        return aggregate == node.aggregate() && !selectorsChanged
            ? node
            : ModelAggregateExpr.of(aggregate, selectors);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCurrentDimensionExpr(CurrentDimensionExpr node) {
        return node;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitIterationNumberExpr(IterationNumberExpr node) {
        return node;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPreviousModelValueExpr(PreviousModelValueExpr node) {
        var cell = apply(node.cell());
        return cell == node.cell()
            ? node
            : PreviousModelValueExpr.of(cell);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPresenceValueExpr(PresenceValueExpr node) {
        var cell = apply(node.cell());
        var whenPresent = apply(node.whenPresent());
        var whenAbsent = apply(node.whenAbsent());
        return cell == node.cell() && whenPresent == node.whenPresent() && whenAbsent == node.whenAbsent()
            ? node
            : PresenceValueExpr.of(node.mode(), cell, whenPresent, whenAbsent);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellPresentPredicate(CellPresentPredicate node) {
        var cell = apply(node.cell());
        return cell == node.cell()
            ? node
            : CellPresentPredicate.of(cell);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitIterationSpec(IterationSpec node) {
        var limit = apply(node.limit());
        var until = apply(node.until());
        return limit == node.limit() && until == node.until()
            ? node
            : IterationSpec.of(limit, until);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitModelRule(ModelRule node) {
        var target = apply(node.target());
        var orderBy = apply(node.orderBy());
        var value = apply(node.value());
        return target == node.target() && orderBy == node.orderBy() && value == node.value()
            ? node
            : ModelRule.of(node.mode(), target, orderBy, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitModelRules(ModelRules node) {
        var iteration = apply(node.iteration());
        List<ModelRule> rules = new ArrayList<>();
        boolean rulesChanged = apply(node.rules(), rules);
        return iteration == node.iteration() && !rulesChanged
            ? node
            : ModelRules.of(node.defaultMode(), node.order(), iteration, rules);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitMainModel(MainModel node) {
        List<ModelColumn> partitions = new ArrayList<>();
        boolean partitionsChanged = apply(node.partitions(), partitions);
        List<ModelColumn> dimensions = new ArrayList<>();
        boolean dimensionsChanged = apply(node.dimensions(), dimensions);
        List<ModelColumn> measures = new ArrayList<>();
        boolean measuresChanged = apply(node.measures(), measures);
        var rules = apply(node.rules());
        return !partitionsChanged && !dimensionsChanged && !measuresChanged && rules == node.rules()
            ? node
            : MainModel.of(node.name(), partitions, dimensions, measures, node.navigationMode(), node.uniquenessMode(), rules);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitReferenceModel(ReferenceModel node) {
        var query = apply(node.query());
        List<ModelColumn> dimensions = new ArrayList<>();
        boolean dimensionsChanged = apply(node.dimensions(), dimensions);
        List<ModelColumn> measures = new ArrayList<>();
        boolean measuresChanged = apply(node.measures(), measures);
        return query == node.query() && !dimensionsChanged && !measuresChanged
            ? node
            : ReferenceModel.of(node.name(), query, dimensions, measures, node.navigationMode(), node.uniquenessMode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitModelClause(ModelClause node) {
        List<ReferenceModel> references = new ArrayList<>();
        boolean referencesChanged = apply(node.references(), references);
        var main = apply(node.main());
        return !referencesChanged && main == node.main()
            ? node
            : ModelClause.of(node.returnRows(), references, main);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellSelectorValue(CellSelector.Value node) {
        var value = apply(node.value());
        return value == node.value()
            ? node
            : CellSelector.Value.of(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellSelectorCondition(CellSelector.Condition node) {
        var predicate = apply(node.predicate());
        return predicate == node.predicate()
            ? node
            : CellSelector.Condition.of(predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitIsAnyPredicate(IsAnyPredicate node) {
        var dimension = apply(node.dimension());
        return dimension == node.dimension()
            ? node
            : IsAnyPredicate.of(dimension);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellForValues(CellFor.Values node) {
        var values = apply(node.values());
        return values == node.values()
            ? node
            : CellFor.Values.of(node.dimensions(), values);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitCellForRange(CellFor.Range node) {
        var likePattern = apply(node.likePattern());
        var from = apply(node.from());
        var to = apply(node.to());
        var step = apply(node.step());
        return likePattern == node.likePattern() && from == node.from() && to == node.to() && step == node.step()
            ? node
            : CellFor.Range.of(node.dimension(), likePattern, from, to, node.direction(), step);
    }

    /**
     * Apples the transformation logic and casts the result to the same type of the node.
     *
     * @param n   the node to transform.
     * @param <T> the actual node type.
     * @return a transformed node.
     */
    @SuppressWarnings("unchecked")
    protected <T extends Node> T apply(T n) {
        return (T) transform(n);
    }

    /**
     * Transforms a declaration or reference in pattern-variable scope.
     *
     * <p>The default implementation preserves the identifier. Subclasses that
     * rename a pattern variable should override this single hook so primary and
     * union declarations, pattern occurrences, subset memberships, skip targets,
     * and scoped expression references remain synchronized.</p>
     *
     * @param identifier pattern-scope identifier
     * @return transformed non-null identifier
     */
    protected Identifier transformPatternIdentifier(Identifier identifier) {
        return identifier;
    }

    /**
     * Applies the transformation logic on a list of items.
     *
     * @param items            an original list of items to transform.
     * @param transformedItems a transformed list of items.
     * @param <T>              the type of the item.
     * @return True if at least one of the items has changed and False otherwise.
     */
    protected <T extends Node> boolean apply(List<T> items, List<T> transformedItems) {
        boolean changed = false;
        for (var item : items) {
            var transformed = apply(item);
            if (transformed != item) {
                changed = true;
                transformedItems.add(transformed);
            }
            else {
                transformedItems.add(item);
            }
        }
        return changed;
    }

    /**
     * Visits an ordered {@link StatementSequence}.
     *
     * @param sequence statement sequence to transform
     * @return transformed sequence, or the original instance if unchanged
     */
    @Override
    public Node visitStatementSequence(StatementSequence sequence) {
        List<Statement> statements = new ArrayList<>(sequence.statements().size());
        if (apply(sequence.statements(), statements)) {
            return StatementSequence.of(statements);
        }
        return sequence;
    }

    /**
     * Visits a dialect-neutral {@link InsertStatement}.
     *
     * @param statement insert statement to transform
     * @return transformed insert statement, or the original instance if unchanged
     */
    @Override
    public Node visitInsertStatement(InsertStatement statement) {
        var table = apply(statement.table());
        var source = apply(statement.source());
        List<StatementHint> hints = new ArrayList<>(statement.hints().size());
        List<Assignment> conflictAssignments = new ArrayList<>(statement.conflictUpdateAssignments().size());
        boolean changed = table != statement.table() || source != statement.source();
        changed |= apply(statement.hints(), hints);
        changed |= apply(statement.conflictUpdateAssignments(), conflictAssignments);
        var conflictWhere = apply(statement.conflictUpdateWhere());
        changed |= conflictWhere != statement.conflictUpdateWhere();
        var output = apply(statement.result());
        changed |= output != statement.result();
        if (changed) {
            return InsertStatement.of(
                statement.insertMode(),
                table,
                statement.columns(),
                source,
                statement.conflictTarget(),
                statement.onConflictAction(),
                conflictAssignments,
                conflictWhere,
                output,
                hints);
        }
        return statement;
    }

    /**
     * Visits a dialect-neutral {@link UpdateStatement}.
     *
     * @param statement update statement to transform
     * @return transformed update statement, or the original instance if unchanged
     */
    @Override
    public Node visitUpdateStatement(UpdateStatement statement) {
        var table = apply(statement.table());
        List<StatementHint> hints = new ArrayList<>(statement.hints().size());
        List<Assignment> assignments = new ArrayList<>(statement.assignments().size());
        List<Join> joins = new ArrayList<>(statement.joins().size());
        List<TableRef> from = new ArrayList<>(statement.from().size());
        boolean changed = table != statement.table();
        changed |= apply(statement.hints(), hints);
        changed |= apply(statement.assignments(), assignments);
        changed |= apply(statement.joins(), joins);
        changed |= apply(statement.from(), from);
        var where = apply(statement.where());
        changed |= where != statement.where();
        var output = apply(statement.result());
        changed |= output != statement.result();
        if (changed) {
            return UpdateStatement.of(table, assignments, joins, from, where, output, hints);
        }
        return statement;
    }

    /**
     * Visits a dialect-neutral {@link DeleteStatement}.
     *
     * @param statement delete statement to transform
     * @return transformed delete statement, or the original instance if unchanged
     */
    @Override
    public Node visitDeleteStatement(DeleteStatement statement) {
        var table = apply(statement.table());
        List<StatementHint> hints = new ArrayList<>(statement.hints().size());
        List<TableRef> using = new ArrayList<>(statement.using().size());
        List<Join> joins = new ArrayList<>(statement.joins().size());
        boolean changed = table != statement.table();
        changed |= apply(statement.hints(), hints);
        changed |= apply(statement.using(), using);
        changed |= apply(statement.joins(), joins);
        var where = apply(statement.where());
        changed |= where != statement.where();
        var output = apply(statement.result());
        changed |= output != statement.result();
        if (changed) {
            return DeleteStatement.of(table, using, joins, where, output, hints);
        }
        return statement;
    }

    /**
     * Visits a dialect-neutral {@link MergeStatement}.
     *
     * @param statement merge statement to transform
     * @return transformed merge statement, or the original instance if unchanged
     */
    @Override
    public Node visitMergeStatement(MergeStatement statement) {
        var target = apply(statement.target());
        List<StatementHint> hints = new ArrayList<>(statement.hints().size());
        var source = apply(statement.source());
        var on = apply(statement.on());
        var topSpec = apply(statement.topSpec());
        var result = apply(statement.result());
        List<MergeClause> clauses = new ArrayList<>(statement.clauses().size());
        boolean changed = target != statement.target()
            || source != statement.source()
            || on != statement.on()
            || topSpec != statement.topSpec()
            || result != statement.result();
        changed |= apply(statement.hints(), hints);
        changed |= apply(statement.clauses(), clauses);
        if (changed) {
            return MergeStatement.of(target, source, on, topSpec, clauses, result, hints);
        }
        return statement;
    }

    @Override
    public Node visitStatementHint(StatementHint hint) {
        List<HintArg> args = new ArrayList<>(hint.args().size());
        boolean changed = apply(hint.args(), args);
        if (changed) {
            return StatementHint.of(hint.name(), args);
        }
        return hint;
    }

    @Override
    public Node visitTableHint(TableHint hint) {
        List<HintArg> args = new ArrayList<>(hint.args().size());
        boolean changed = apply(hint.args(), args);
        if (changed) {
            return TableHint.of(hint.name(), args);
        }
        return hint;
    }

    @Override
    public Node visitIdentifierHintArg(IdentifierHintArg arg) {
        return arg;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitGroupedHintArg(GroupedHintArg arg) {
        List<HintArg> args = new ArrayList<>(arg.args().size());
        return apply(arg.args(), args) ? GroupedHintArg.of(args) : arg;
    }

    @Override
    public Node visitQualifiedNameHintArg(QualifiedNameHintArg arg) {
        return arg;
    }

    @Override
    public Node visitExpressionHintArg(ExpressionHintArg arg) {
        var value = apply(arg.value());
        if (value != arg.value()) {
            return HintArg.expression(value);
        }
        return arg;
    }

    /**
     * Visits a {@link MergeClause}.
     *
     * @param clause merge clause to transform
     * @return transformed merge clause, or the original instance if unchanged
     */
    @Override
    public Node visitMergeClause(MergeClause clause) {
        var condition = apply(clause.condition());
        var action = apply(clause.action());
        if (condition != clause.condition() || action != clause.action()) {
            return MergeClause.of(clause.matchType(), condition, action);
        }
        return clause;
    }

    /**
     * Visits a {@link MergeUpdateAction}.
     *
     * @param action merge-update action to transform
     * @return transformed action, or the original instance if unchanged
     */
    @Override
    public Node visitMergeUpdateAction(MergeUpdateAction action) {
        List<Assignment> assignments = new ArrayList<>(action.assignments().size());
        if (apply(action.assignments(), assignments)) {
            return MergeUpdateAction.of(assignments);
        }
        return action;
    }

    /**
     * Visits a {@link MergeDeleteAction}.
     *
     * @param action merge-delete action to transform
     * @return transformed action, or the original instance if unchanged
     */
    @Override
    public Node visitMergeDeleteAction(MergeDeleteAction action) {
        return action;
    }

    /**
     * Visits a {@link MergeDoNothingAction}.
     *
     * @param action merge-do-nothing action to transform
     * @return transformed action, or the original instance if unchanged
     */
    @Override
    public Node visitMergeDoNothingAction(MergeDoNothingAction action) {
        return action;
    }

    /**
     * Visits a {@link MergeInsertAction}.
     *
     * @param action merge-insert action to transform
     * @return transformed action, or the original instance if unchanged
     */
    @Override
    public Node visitMergeInsertAction(MergeInsertAction action) {
        var values = apply(action.values());
        if (values != action.values()) {
            return MergeInsertAction.of(action.columns(), values);
        }
        return action;
    }

    /**
     * Visits a DML {@link ResultClause}.
     *
     * @param clause result clause to transform
     * @return transformed result clause, or the original instance if unchanged
     */
    @Override
    public Node visitResultClause(ResultClause clause) {
        List<ResultItem> items = new ArrayList<>(clause.items().size());
        boolean changed = apply(clause.items(), items);
        var target = apply(clause.target());
        changed |= target != clause.target();
        if (changed) {
            return ResultClause.of(items, target);
        }
        return clause;
    }

    /**
     * Visits a DML {@link StarResultItem}.
     *
     * @param i star result item
     * @return transformed result item, or the original instance if unchanged.
     */
    @Override
    public Node visitStarResultItem(StarResultItem i) {
        return i;
    }

    /**
     * Visits a DML {@link ExprResultItem}.
     *
     * @param i expr result item
     * @return transformed result item, or the original instance if unchanged.
     */
    @Override
    public Node visitExprResultItem(ExprResultItem i) {
        var expr = apply(i.expr());
        if (expr != i.expr()) {
            return ExprResultItem.of(expr, i.alias());
        }
        return i;
    }

    /**
     * Visits a DML {@link QualifiedStarResultItem}.
     *
     * @param i qualified star result item
     * @return transformed result item, or the original instance if unchanged.
     */
    @Override
    public Node visitQualifiedStarResultItem(QualifiedStarResultItem i) {
        return i;
    }

    /**
     * Visits a SQL Server {@link OutputStarResultItem}.
     *
     * @param i output-star result item
     * @return transformed result item, or the original instance if unchanged.
     */
    @Override
    public Node visitOutputStarResultItem(OutputStarResultItem i) {
        return i;
    }

    /**
     * Visits a DML {@link RelationResultTarget} target.
     *
     * @param relationTarget relation result target to transform
     * @return transformed relation result target, or the original instance if unchanged
     */
    @Override
    public Node visitRelationResultTarget(RelationResultTarget relationTarget) {
        var target = apply(relationTarget.target());
        if (target != relationTarget.target()) {
            return RelationResultTarget.of(target, relationTarget.columns());
        }
        return relationTarget;
    }

    /**
     * Visits a variable DML result target.
     *
     * @param target variable result target to transform
     * @return transformed variable result target, or the original instance if unchanged
     */
    @Override
    public Node visitVariableResultTarget(VariableResultTarget target) {
        List<ParamExpr> variables = new ArrayList<>(target.variables().size());
        if (apply(target.variables(), variables)) {
            return VariableResultTarget.of(variables);
        }
        return target;
    }

    /**
     * Visits a single {@link Assignment}.     *
     *
     * @param assignment assignment to transform
     * @return transformed assignment, or the original instance if unchanged
     */
    @Override
    public Node visitAssignment(Assignment assignment) {
        var value = apply(assignment.value());
        if (value != assignment.value()) {
            return Assignment.of(assignment.column(), value);
        }
        return assignment;
    }

    /**
     * Visits a {@link CaseExpr} node representing a {@code CASE WHEN ... THEN ... END} expression.
     *
     * @param c the case expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitCaseExpr(CaseExpr c) {
        List<WhenThen> whens = new ArrayList<>(c.whens().size());
        boolean changed = apply(c.whens(), whens);
        var elseExpr = apply(c.elseExpr());
        if (changed || elseExpr != c.elseExpr()) {
            return CaseExpr.of(whens, elseExpr);
        }
        return c;
    }

    /**
     * Visits a {@link ColumnExpr} node referencing a table column.
     *
     * @param c the column expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitColumnExpr(ColumnExpr c) {
        return c;
    }

    /**
     * Visits a SQL Server {@link OutputColumnExpr}.
     *
     * @param c the result column expression
     * @return transformed node if changed, or the original instance otherwise
     */
    @Override
    public Node visitOutputColumnExpr(OutputColumnExpr c) {
        return c;
    }

    /**
     * Visits a {@link FunctionExpr} node representing a function call.
     *
     * @param f the function expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitFunctionExpr(FunctionExpr f) {
        List<FunctionExpr.Arg> args = new ArrayList<>();
        boolean changed = apply(f.args(), args);
        var orderBy = apply(f.orderBy());
        changed |= orderBy != f.orderBy();
        var withinGroup = apply(f.withinGroup());
        changed |= withinGroup != f.withinGroup();
        var filter = apply(f.filter());
        changed |= filter != f.filter();
        var over = apply(f.over());
        changed |= over != f.over();
        if (changed) {
            return FunctionExpr.of(f.name(), args, f.distinctArg(), orderBy, withinGroup, filter, over);
        }
        return f;
    }

    /**
     * Visits a {@link SequenceValueExpr} leaf node.
     *
     * @param expr sequence value expression
     * @return the original sequence value expression
     */
    @Override
    public Node visitSequenceValueExpr(SequenceValueExpr expr) {
        return expr;
    }

    /**
     * Visits a {@link PriorExpr} node.
     *
     * @param expr prior expression
     * @return transformed prior expression, or the original instance if unchanged
     */
    @Override
    public Node visitPriorExpr(PriorExpr expr) {
        var inner = apply(expr.expr());
        if (inner != expr.expr()) {
            return PriorExpr.of(inner);
        }
        return expr;
    }

    /**
     * Visits a {@link FunctionExpr.Arg} node representing a single argument of a function call.
     *
     * @param a the function argument
     * @return a result produced by the visitor
     */
    @Override
    public Node visitFunctionArgExpr(FunctionExpr.Arg a) {
        if (a instanceof FunctionExpr.Arg.ExprArg e) {
            var expr = apply(e.expr());
            if (expr != e.expr()) {
                return FunctionExpr.Arg.expr(expr);
            }
            return e;
        }
        return a;
    }

    /**
     * Visits an {@link AnonymousParamExpr} node.
     * <p>
     * The default implementation returns the parameter unchanged, indicating
     * that this transformer does not alter anonymous parameters.
     * Subclasses may override this method to rewrite the parameter, assign
     * new positions, normalize parameter usage, or collect metadata.
     *
     * @param p the anonymous positional parameter expression
     * @return the transformed node, or {@code p} if no changes are required
     */
    @Override
    public Node visitAnonymousParamExpr(AnonymousParamExpr p) {
        return p;
    }

    /**
     * Visits a {@link NamedParamExpr} node.
     * <p>
     * The default implementation returns the parameter unchanged.
     * Transformers that normalize parameters (e.g., converting named
     * parameters into anonymous ones) may override this method to replace the
     * parameter with a different {@link ParamExpr} instance or update internal
     * lookup tables.
     *
     * @param p the named parameter expression
     * @return the transformed node, or {@code p} if no changes are required
     */
    @Override
    public Node visitNamedParamExpr(NamedParamExpr p) {
        return p;
    }

    /**
     * Visits an {@link OrdinalParamExpr} node.
     * <p>
     * This implementation returns the parameter unchanged.
     * Transformers may override this method if they need to rewrite ordinal
     * parameters (for example, to normalize index values or convert ordinal
     * parameters to anonymous parameters when preparing for ANSI rendering).
     *
     * @param p the ordinal positional parameter expression
     * @return the transformed node, or {@code p} if no changes are required
     */
    @Override
    public Node visitOrdinalParamExpr(OrdinalParamExpr p) {
        return p;
    }

    /**
     * Visits {@link LiteralExpr} node representing a literal.
     *
     * @param l the literal expression
     * @return a result produced by the visitor.
     */
    @Override
    public Node visitLiteralExpr(LiteralExpr l) {
        return l;
    }

    /**
     * Visits a {@link DateLiteralExpr} node representing a {@code DATE '...'} literal.
     *
     * @param l the date literal expression
     * @return the transformed node
     */
    @Override
    public Node visitDateLiteralExpr(DateLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link TimeLiteralExpr} node representing a {@code TIME '...'} literal.
     *
     * @param l the time literal expression
     * @return the transformed node
     */
    @Override
    public Node visitTimeLiteralExpr(TimeLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link TimestampLiteralExpr} node representing a {@code TIMESTAMP '...'} literal.
     *
     * @param l the timestamp literal expression
     * @return the transformed node
     */
    @Override
    public Node visitTimestampLiteralExpr(TimestampLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits an {@link IntervalLiteralExpr} node representing an {@code INTERVAL '...'} literal.
     *
     * @param l the interval literal expression
     * @return the transformed node
     */
    @Override
    public Node visitIntervalLiteralExpr(IntervalLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link BitStringLiteralExpr} node representing a bit string literal.
     *
     * @param l the bit string literal expression
     * @return the transformed node
     */
    @Override
    public Node visitBitStringLiteralExpr(BitStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link HexStringLiteralExpr} node representing a hex string literal.
     *
     * @param l the hex string literal expression
     * @return the transformed node
     */
    @Override
    public Node visitHexStringLiteralExpr(HexStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link EscapeStringLiteralExpr} node representing a PostgreSQL escape string literal.
     *
     * @param l the escape string literal expression
     * @return the transformed node
     */
    @Override
    public Node visitEscapeStringLiteralExpr(EscapeStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link DollarStringLiteralExpr} node representing a PostgreSQL dollar-quoted string literal.
     *
     * @param l the dollar-quoted string literal expression
     * @return the transformed node
     */
    @Override
    public Node visitDollarStringLiteralExpr(DollarStringLiteralExpr l) {
        return visitLiteralExpr(l);
    }

    /**
     * Visits a {@link RowExpr} node representing a row value constructor
     * such as {@code (a, b, c)}.
     *
     * @param v the row expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitRowExpr(RowExpr v) {
        List<Expression> items = new ArrayList<>();
        if (apply(v.items(), items)) {
            return RowExpr.of(items);
        }
        return v;
    }

    /**
     * Visits a {@link QueryExpr} node representing a scalar subquery
     * used as an expression.
     *
     * @param v the query expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitQueryExpr(QueryExpr v) {
        var query = apply(v.subquery());
        if (query != v.subquery()) {
            return QueryExpr.of(query);
        }
        return v;
    }

    /**
     * Visits a {@link RowListExpr} node representing a list of row expressions,
     * for example {@code ((1,2),(3,4))} used in {@code IN} predicates or value sets.
     *
     * @param v the row list expression
     * @return a result produced by the visitor
     */
    @Override
    public Node visitRowListExpr(RowListExpr v) {
        List<RowExpr> rows = new ArrayList<>();
        if (apply(v.rows(), rows)) {
            return RowListExpr.of(rows);
        }
        return v;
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
    public Node visitExprSelectItem(ExprSelectItem i) {
        var expr = apply(i.expr());
        if (expr != i.expr()) {
            return ExprSelectItem.of(expr, i.alias());
        }
        return i;
    }

    @Override
    public Node visitStarSelectItem(StarSelectItem i) {
        return i;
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
    public Node visitQualifiedStarSelectItem(QualifiedStarSelectItem i) {
        return i;
    }

    /**
     * Visits a base {@link Table} reference.
     *
     * @param t the table being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitTable(Table t) {
        List<TableHint> hints = new ArrayList<>(t.hints().size());
        boolean changed = apply(t.hints(), hints);
        var version = apply(t.version());
        var partitionSpec = apply(t.partitionSpec());
        changed |= version != t.version() || partitionSpec != t.partitionSpec();
        if (changed) {
            return Table.of(t.schema(), t.name(), t.alias(), t.inheritance(), hints, version, partitionSpec);
        }
        return t;
    }

    /**
     * Visits a {@link QueryTable}, representing a derived table
     * or subquery used in the {@code FROM} clause.
     *
     * @param t the query table being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitQueryTable(QueryTable t) {
        var query = apply(t.query());
        if (query != t.query()) {
            return QueryTable.of(query, t.alias(), t.columnAliases());
        }
        return t;
    }

    /**
     * Visits a {@link ValuesTable}, representing an inline {@code VALUES} construct.
     *
     * @param t the values table being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitValuesTable(ValuesTable t) {
        var rows = apply(t.values());
        if (rows != t.values()) {
            return ValuesTable.of(rows, t.alias(), t.columnAliases());
        }
        return t;
    }

    /**
     * Visits a {@link FunctionTable}, representing function call.
     *
     * @param t the function table being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitFunctionTable(FunctionTable t) {
        var func = apply(t.function());
        if (func != t.function()) {
            return FunctionTable.of(func, t.columnAliases(), t.alias(), t.ordinality());
        }
        return t;
    }

    /**
     * Visits a {@link JsonTable}.
     *
     * @param t JSON table reference to transform
     * @return transformed JSON table reference, or the original instance if unchanged
     */
    @Override
    public Node visitJsonTableRef(JsonTable t) {
        var json = apply(t.json());
        List<JsonTableColumn> columns = new ArrayList<>(t.columns().size());
        boolean columnsChanged = apply(t.columns(), columns);
        if (json != t.json() || columnsChanged) {
            return JsonTable.of(json, t.rootPath(), columns, t.alias());
        }
        return t;
    }

    /**
     * Visits a {@link VariableTable}.
     *
     * @param t table-variable reference to transform
     * @return transformed table-variable reference, or the original instance if unchanged
     */
    @Override
    public Node visitVariableTable(VariableTable t) {
        return t;
    }

    /**
     * Visits a scalar JSON table column.
     *
     * @param column scalar JSON table column to transform
     * @return transformed scalar column, or the original instance if unchanged
     */
    @Override
    public Node visitJsonTableScalarColumn(JsonTableScalarColumn column) {
        var type = apply(column.type());
        var onEmpty = apply(column.onEmpty());
        var onError = apply(column.onError());
        if (type != column.type() || onEmpty != column.onEmpty() || onError != column.onError()) {
            return JsonTableScalarColumn.of(column.name(), type, column.path(), column.wrapper(), onEmpty, onError);
        }
        return column;
    }

    /**
     * Visits an ordinality JSON table column.
     *
     * @param column ordinality JSON table column to transform
     * @return original ordinality column
     */
    @Override
    public Node visitJsonTableOrdinalityColumn(JsonTableOrdinalityColumn column) {
        return column;
    }

    /**
     * Visits an existence-test JSON table column.
     *
     * @param column existence-test JSON table column to transform
     * @return transformed existence-test column, or the original instance if unchanged
     */
    @Override
    public Node visitJsonTableExistsColumn(JsonTableExistsColumn column) {
        var type = apply(column.type());
        var onError = apply(column.onError());
        if (type != column.type() || onError != column.onError()) {
            return JsonTableExistsColumn.of(column.name(), type, column.path(), onError);
        }
        return column;
    }

    /**
     * Visits a nested-path JSON table column group.
     *
     * @param column nested-path JSON table column group to transform
     * @return transformed nested-path group, or the original instance if unchanged
     */
    @Override
    public Node visitJsonTableNestedPathColumn(JsonTableNestedPathColumn column) {
        List<JsonTableColumn> columns = new ArrayList<>(column.columns().size());
        boolean columnsChanged = apply(column.columns(), columns);
        if (columnsChanged) {
            return JsonTableNestedPathColumn.of(column.path(), columns);
        }
        return column;
    }

    /**
     * Visits a JSON table behavior.
     *
     * @param behavior JSON table behavior to transform
     * @return transformed behavior, or the original instance if unchanged
     */
    @Override
    public Node visitJsonTableBehavior(JsonTableBehavior behavior) {
        var defaultExpression = apply(behavior.defaultExpression());
        if (defaultExpression != behavior.defaultExpression()) {
            return JsonTableBehavior.of(behavior.kind(), defaultExpression);
        }
        return behavior;
    }

    /**
     * Transforms a pattern-recognition relation and preserves structural sharing.
     *
     * @param table relation to transform
     * @return transformed relation, or the original instance when unchanged
     */
    @Override
    public Node visitPatternRecognitionTable(PatternRecognitionTable table) {
        var source = apply(table.source());
        var partitionBy = apply(table.partitionBy());
        var orderBy = apply(table.orderBy());
        List<PatternMeasure> measures = new ArrayList<>(table.measures().size());
        boolean changed = source != table.source()
            || partitionBy != table.partitionBy()
            || orderBy != table.orderBy();
        changed |= apply(table.measures(), measures);
        var rowsPerMatch = apply(table.rowsPerMatch());
        var afterMatchSkip = apply(table.afterMatchSkip());
        var pattern = apply(table.pattern());
        changed |= rowsPerMatch != table.rowsPerMatch()
            || afterMatchSkip != table.afterMatchSkip()
            || pattern != table.pattern();
        List<PatternSubset> subsets = new ArrayList<>(table.subsets().size());
        List<PatternDefinition> definitions = new ArrayList<>(table.definitions().size());
        changed |= apply(table.subsets(), subsets);
        changed |= apply(table.definitions(), definitions);
        if (changed) {
            return PatternRecognitionTable.of(
                source,
                partitionBy,
                orderBy,
                measures,
                rowsPerMatch,
                afterMatchSkip,
                pattern,
                subsets,
                definitions,
                table.alias()
            );
        }
        return table;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternMeasure(PatternMeasure measure) {
        var expression = apply(measure.expression());
        return expression == measure.expression()
            ? measure
            : PatternMeasure.of(expression, measure.alias());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternDefinition(PatternDefinition definition) {
        var variable = requirePatternIdentifier(definition.variable());
        var condition = apply(definition.condition());
        return variable.equals(definition.variable()) && condition == definition.condition()
            ? definition
            : PatternDefinition.of(variable, condition);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternSubset(PatternSubset subset) {
        var name = requirePatternIdentifier(subset.name());
        List<Identifier> variables = new ArrayList<>(subset.variables().size());
        boolean changed = !name.equals(subset.name());
        for (var variable : subset.variables()) {
            var transformed = requirePatternIdentifier(variable);
            changed |= !transformed.equals(variable);
            variables.add(transformed);
        }
        return changed ? PatternSubset.of(name, variables) : subset;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitRowsPerMatch(RowsPerMatch rowsPerMatch) {
        return rowsPerMatch;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitAfterMatchSkip(AfterMatchSkip afterMatchSkip) {
        if (afterMatchSkip.variable() == null) {
            return afterMatchSkip;
        }
        var variable = requirePatternIdentifier(afterMatchSkip.variable());
        return variable.equals(afterMatchSkip.variable())
            ? afterMatchSkip
            : AfterMatchSkip.of(afterMatchSkip.kind(), afterMatchSkip.position(), variable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternVariable(MatchPattern.Variable pattern) {
        var name = requirePatternIdentifier(pattern.name());
        return name.equals(pattern.name()) ? pattern : MatchPattern.Variable.of(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternSequence(MatchPattern.Sequence pattern) {
        List<MatchPattern> elements = new ArrayList<>(pattern.elements().size());
        return apply(pattern.elements(), elements) ? MatchPattern.Sequence.of(elements) : pattern;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternAlternation(MatchPattern.Alternation pattern) {
        List<MatchPattern> alternatives = new ArrayList<>(pattern.alternatives().size());
        return apply(pattern.alternatives(), alternatives)
            ? MatchPattern.Alternation.of(alternatives)
            : pattern;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternPermutation(MatchPattern.Permutation pattern) {
        List<MatchPattern> elements = new ArrayList<>(pattern.elements().size());
        return apply(pattern.elements(), elements) ? MatchPattern.Permutation.of(elements) : pattern;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternAnchor(MatchPattern.Anchor pattern) {
        return pattern;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitEmptyPattern(MatchPattern.Empty pattern) {
        return pattern;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternExclusion(MatchPattern.Exclusion pattern) {
        var child = apply(pattern.pattern());
        return child == pattern.pattern() ? pattern : MatchPattern.Exclusion.of(child);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitQuantifiedPattern(MatchPattern.Quantified pattern) {
        var child = apply(pattern.pattern());
        return child == pattern.pattern()
            ? pattern
            : MatchPattern.Quantified.of(child, pattern.minimum(), pattern.maximum(), pattern.reluctant());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternColumnExpr(PatternColumnExpr expression) {
        var variable = requirePatternIdentifier(expression.variable());
        return variable.equals(expression.variable())
            ? expression
            : PatternColumnExpr.of(variable, expression.column());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitClassifierExpr(ClassifierExpr expression) {
        if (expression.variable() == null) {
            return expression;
        }
        var variable = requirePatternIdentifier(expression.variable());
        return variable.equals(expression.variable()) ? expression : ClassifierExpr.of(variable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitMatchNumberExpr(MatchNumberExpr expression) {
        return expression;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternNavigationExpr(PatternNavigationExpr expression) {
        var child = apply(expression.expression());
        var offset = apply(expression.offset());
        return child == expression.expression() && offset == expression.offset()
            ? expression
            : PatternNavigationExpr.of(expression.kind(), child, offset);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitPatternEvaluationExpr(PatternEvaluationExpr expression) {
        var child = apply(expression.expression());
        return child == expression.expression()
            ? expression
            : PatternEvaluationExpr.of(expression.mode(), child);
    }

    private Identifier requirePatternIdentifier(Identifier identifier) {
        return Objects.requireNonNull(
            transformPatternIdentifier(identifier),
            "transformPatternIdentifier returned null"
        );
    }

    /**
     * Visits a {@link PivotTable}.
     *
     * @param t pivot table reference to transform
     * @return transformed pivot table reference, or the original instance if unchanged
     */
    @Override
    public Node visitPivotTable(PivotTable t) {
        var source = apply(t.source());
        List<PivotMeasure> measures = new ArrayList<>(t.measures().size());
        boolean measuresChanged = apply(t.measures(), measures);
        var forExpression = apply(t.forExpression());
        List<PivotValue> values = new ArrayList<>(t.values().size());
        boolean valuesChanged = apply(t.values(), values);
        if (source != t.source() || measuresChanged || forExpression != t.forExpression() || valuesChanged) {
            return PivotTable.of(source, measures, forExpression, values, t.alias());
        }
        return t;
    }

    /**
     * Visits a {@link SampledTable}.
     *
     * @param t sampled table to transform
     * @return transformed sampled table, or the original instance if unchanged
     */
    @Override
    public Node visitSampledTable(SampledTable t) {
        var source = apply(t.source());
        var sample = apply(t.sampleSpec());
        if (source != t.source() || sample != t.sampleSpec()) {
            return SampledTable.of(source, sample, t.alias());
        }
        return t;
    }

    /**
     * Visits an {@link UnpivotTable}.
     *
     * @param t unpivot table reference to transform
     * @return transformed unpivot table reference, or the original instance if unchanged
     */
    @Override
    public Node visitUnpivotTable(UnpivotTable t) {
        var source = apply(t.source());
        List<UnpivotInput> inputs = new ArrayList<>(t.inputs().size());
        boolean inputsChanged = apply(t.inputs(), inputs);
        if (source != t.source() || inputsChanged) {
            return UnpivotTable.of(source, t.valueColumns(), t.nameColumn(), inputs, t.nullTreatment(), t.alias());
        }
        return t;
    }

    /**
     * Visits a {@link PivotMeasure}.
     *
     * @param measure pivot measure to transform
     * @return transformed pivot measure, or the original instance if unchanged
     */
    @Override
    public Node visitPivotMeasure(PivotMeasure measure) {
        var aggregateFunction = apply(measure.aggregateFunction());
        if (aggregateFunction != measure.aggregateFunction()) {
            return PivotMeasure.of(aggregateFunction, measure.alias());
        }
        return measure;
    }

    /**
     * Visits a {@link PivotValue}.
     *
     * @param value pivot value to transform
     * @return transformed pivot value, or the original instance if unchanged
     */
    @Override
    public Node visitPivotValue(PivotValue value) {
        var expr = apply(value.value());
        if (expr != value.value()) {
            return PivotValue.of(expr, value.alias());
        }
        return value;
    }

    /**
     * Visits an {@link UnpivotInput}.
     *
     * @param input unpivot input to transform
     * @return transformed unpivot input, or the original instance if unchanged
     */
    @Override
    public Node visitUnpivotInput(UnpivotInput input) {
        var label = apply(input.label());
        if (label != input.label()) {
            return UnpivotInput.of(input.sourceColumns(), label);
        }
        return input;
    }

    /**
     * Visits an {@link OnJoin}, a join with an {@code ON} predicate and a specific join kind
     * (INNER, LEFT, RIGHT, or FULL).
     *
     * @param j the join being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitOnJoin(OnJoin j) {
        var table = apply(j.right());
        var predicate = apply(j.on());
        if (table != j.right() || predicate != j.on()) {
            return OnJoin.of(table, j.kind(), predicate);
        }
        return j;
    }

    /**
     * Visits a {@link CrossJoin}, representing a {@code CROSS JOIN} between two sources.
     *
     * @param j the cross join being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitCrossJoin(CrossJoin j) {
        var table = apply(j.right());
        if (table != j.right()) {
            return CrossJoin.of(table);
        }
        return j;
    }

    /**
     * Visits a {@link NaturalJoin}, representing a {@code NATURAL JOIN}.
     *
     * @param j the natural join being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitNaturalJoin(NaturalJoin j) {
        var table = apply(j.right());
        if (table != j.right()) {
            return NaturalJoin.of(table);
        }
        return j;
    }

    /**
     * Visits a {@link UsingJoin}, representing a join with a {@code USING(...)} clause.
     *
     * @param j the using join being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitUsingJoin(UsingJoin j) {
        var table = apply(j.right());
        if (table != j.right()) {
            return UsingJoin.of(table, j.kind(), j.usingColumns());
        }
        return j;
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
    public Node visitGroupBy(GroupBy g) {
        List<GroupItem> items = new ArrayList<>();
        if (apply(g.items(), items)) {
            return GroupBy.of(items);
        }
        return g;
    }

    /**
     * Visits a simple {@link GroupItem.SimpleGroupItem}, representing an individual
     * grouping expression within a {@code GROUP BY} clause.
     *
     * @param i the grouping item being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public Node visitSimpleGroupItem(GroupItem.SimpleGroupItem i) {
        var expr = apply(i.expr());
        if (expr != i.expr()) {
            return GroupItem.of(expr);
        }
        return i;
    }

    /**
     * Visits a {@link GroupItem.GroupingSets} node.
     *
     * @param i the grouping sets node
     * @return transformed node
     */
    @Override
    public Node visitGroupingSets(GroupItem.GroupingSets i) {
        List<GroupItem> elements = new ArrayList<>();
        if (apply(i.sets(), elements)) {
            return GroupItem.groupingSets(elements);
        }
        return i;
    }

    /**
     * Visits a {@link GroupItem.GroupingSet} node.
     *
     * @param i the grouping set node
     * @return transformed node
     */
    @Override
    public Node visitGroupingSet(GroupItem.GroupingSet i) {
        List<GroupItem> items = new ArrayList<>();
        if (apply(i.items(), items)) {
            return GroupItem.groupingSet(items);
        }
        return i;
    }

    /**
     * Visits a {@link GroupItem.Rollup} node.
     *
     * @param i the rollup node
     * @return transformed node
     */
    @Override
    public Node visitRollup(GroupItem.Rollup i) {
        List<GroupItem> items = new ArrayList<>();
        if (apply(i.items(), items)) {
            return GroupItem.rollup(items);
        }
        return i;
    }

    /**
     * Visits a {@link GroupItem.Cube} node.
     *
     * @param i the cube node
     * @return transformed node
     */
    @Override
    public Node visitCube(GroupItem.Cube i) {
        List<GroupItem> items = new ArrayList<>();
        if (apply(i.items(), items)) {
            return GroupItem.cube(items);
        }
        return i;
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
    public Node visitOrderBy(OrderBy o) {
        List<OrderItem> items = new ArrayList<>();
        if (apply(o.items(), items)) {
            return OrderBy.of(items);
        }
        return o;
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
    public Node visitOrderItem(OrderItem i) {
        var expr = apply(i.expr());
        if (expr != i.expr()) {
            return OrderItem.of(expr, i.ordinal(), i.direction(), i.nulls(), i.collate(), i.usingOperator());
        }
        return i;
    }

    /**
     * Visits a {@link LimitOffset} node that represents the
     * pagination segment of a SQL query.
     *
     * @param l the pagination node being visited (never {@code null})
     * @return a result value, or {@code null} if {@code <R>} is {@link Void}
     */
    @Override
    public Node visitLimitOffset(LimitOffset l) {
        var limit = apply(l.limit());
        var offset = apply(l.offset());
        if (limit != l.limit() || offset != l.offset()) {
            return LimitOffset.of(limit, offset, l.limitAll());
        }
        return l;
    }

    /**
     * Visits a {@link TopSpec} node.
     *
     * @param t top specification to transform
     * @return transformed top specification, or the original instance if unchanged
     */
    @Override
    public Node visitTopSpec(TopSpec t) {
        var count = apply(t.count());
        if (count != t.count()) {
            return TopSpec.of(count, t.percent(), t.withTies());
        }
        return t;
    }

    /**
     * Visits an {@link AnyAllPredicate}, representing
     * {@code <expr> = ANY(<source>)} or {@code <expr> > ALL(<source>)} constructs.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitAnyAllPredicate(AnyAllPredicate p) {
        var lhs = apply(p.lhs());
        var source = apply(p.source());
        if (lhs != p.lhs() || source != p.source()) {
            return AnyAllPredicate.of(lhs, p.operator(), source, p.quantifier());
        }
        return p;
    }

    /**
     * Visits a {@link BetweenPredicate}, representing a {@code BETWEEN} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitBetweenPredicate(BetweenPredicate p) {
        var value = apply(p.value());
        var lower = apply(p.lower());
        var upper = apply(p.upper());
        if (value != p.value() || lower != p.lower() || upper != p.upper()) {
            return BetweenPredicate.of(value, lower, upper, p.symmetric(), p.negated());
        }
        return p;
    }

    /**
     * Visits a {@link ComparisonPredicate}, representing a comparison operator such as
     * {@code =}, {@code <>}, {@code <}, {@code >}, {@code <=}, or {@code >=}.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitComparisonPredicate(ComparisonPredicate p) {
        var lhs = apply(p.lhs());
        var rhs = apply(p.rhs());
        if (lhs != p.lhs() || rhs != p.rhs()) {
            return ComparisonPredicate.of(lhs, p.operator(), rhs);
        }
        return p;
    }

    /**
     * Visits an {@link ExistsPredicate}, representing an {@code EXISTS(subquery)} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitExistsPredicate(ExistsPredicate p) {
        var subquery = apply(p.subquery());
        if (subquery != p.subquery()) {
            return ExistsPredicate.of(subquery, p.negated());
        }
        return p;
    }

    /**
     * Visits an {@link InPredicate}, representing an {@code IN(...)} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitInPredicate(InPredicate p) {
        var lhs = apply(p.lhs());
        var rhs = apply(p.rhs());
        if (lhs != p.lhs() || rhs != p.rhs()) {
            return InPredicate.of(lhs, rhs, p.negated());
        }
        return p;
    }

    /**
     * Visits an {@link IsNullPredicate}, representing an {@code IS [NOT] NULL} test.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitIsNullPredicate(IsNullPredicate p) {
        var expr = apply(p.expr());
        if (expr != p.expr()) {
            return IsNullPredicate.of(expr, p.negated());
        }
        return p;
    }

    /**
     * Visits a {@link LikePredicate}, representing a {@code LIKE} or {@code NOT LIKE} pattern match.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitLikePredicate(LikePredicate p) {
        var value = apply(p.value());
        var pattern = apply(p.pattern());
        var escape = apply(p.escape());
        if (value != p.value() || pattern != p.pattern() || escape != p.escape()) {
            return LikePredicate.of(p.mode(), value, pattern, escape, p.negated());
        }
        return p;
    }

    /**
     * Visits a {@link NotPredicate}, representing logical negation ({@code NOT ...}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitNotPredicate(NotPredicate p) {
        var expr = apply(p.inner());
        if (expr != p.inner()) {
            return NotPredicate.of(expr);
        }
        return p;
    }

    /**
     * Visits a {@link UnaryPredicate}, representing a single-operand predicate such as
     * {@code TRUE}, {@code active}, or other unary forms.
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitUnaryPredicate(UnaryPredicate p) {
        var expr = apply(p.expr());
        if (expr != p.expr()) {
            return UnaryPredicate.of(expr);
        }
        return p;
    }

    /**
     * Visits an {@link AndPredicate}, representing a logical conjunction ({@code AND}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitAndPredicate(AndPredicate p) {
        var lhs = apply(p.lhs());
        var rhs = apply(p.rhs());
        if (lhs != p.lhs() || rhs != p.rhs()) {
            return AndPredicate.of(lhs, rhs);
        }
        return p;
    }

    /**
     * Visits an {@link OrPredicate}, representing a logical disjunction ({@code OR}).
     *
     * @param p the predicate being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitOrPredicate(OrPredicate p) {
        var lhs = apply(p.lhs());
        var rhs = apply(p.rhs());
        if (lhs != p.lhs() || rhs != p.rhs()) {
            return OrPredicate.of(lhs, rhs);
        }
        return p;
    }

    /**
     * Transforms a node evaluated against a SELECT block's output row namespace.
     * Subclasses can distinguish MODEL output columns from input-row expressions.
     *
     * @param query owning query
     * @param node  output expression or clause
     * @param <T>   node type
     * @return transformed node
     */
    protected <T extends Node> T applySelectOutput(SelectQuery query, T node) {
        return apply(node);
    }

    /**
     * Transforms a list evaluated against a SELECT block's output row namespace.
     *
     * @param query  owning query
     * @param nodes  input nodes
     * @param output transformed nodes
     * @param <T>    node type
     * @return whether any node changed
     */
    protected <T extends Node> boolean applySelectOutput(SelectQuery query, List<T> nodes, List<T> output) {
        boolean changed = false;
        for (var node : nodes) {
            var transformed = applySelectOutput(query, node);
            output.add(transformed);
            changed |= transformed != node;
        }
        return changed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node visitSelectQuery(SelectQuery q) {
        List<SelectItem> items = new ArrayList<>();
        boolean changed = applySelectOutput(q, q.items(), items);
        List<StatementHint> statementHints = new ArrayList<>(q.hints().size());
        changed |= apply(q.hints(), statementHints);
        var distinct = applySelectOutput(q, q.distinct());
        changed |= distinct != q.distinct();
        var topSpec = apply(q.topSpec());
        changed |= topSpec != q.topSpec();
        var from = apply(q.from());
        changed |= from != q.from();
        List<Join> joins = new ArrayList<>();
        changed |= apply(q.joins(), joins);
        var where = apply(q.where());
        changed |= where != q.where();
        var hierarchical = apply(q.hierarchical());
        changed |= hierarchical != q.hierarchical();
        var groupBy = apply(q.groupBy());
        changed |= groupBy != q.groupBy();
        var model = apply(q.model());
        changed |= model != q.model();
        var having = apply(q.having());
        changed |= having != q.having();
        List<WindowDef> windows = new ArrayList<>();
        changed |= applySelectOutput(q, q.windows(), windows);
        var orderBy = applySelectOutput(q, q.orderBy());
        changed |= orderBy != q.orderBy();
        var limitOffset = apply(q.limitOffset());
        changed |= limitOffset != q.limitOffset();
        var lockFor = apply(q.lockFor());
        changed |= lockFor != q.lockFor();
        if (changed) {
            var builder = SelectQuery.builder()
                .select(items)
                .hints(statementHints)
                .distinct(distinct)
                .top(topSpec)
                .from(from)
                .join(joins)
                .where(where)
                .hierarchical(hierarchical)
                .having(having)
                .model(model)
                .window(windows);

            if (groupBy != null) {
                builder.groupBy(groupBy.items());
            }
            if (orderBy != null) {
                builder.orderBy(orderBy.items());
            }
            if (limitOffset != null) {
                builder.limitOffset(limitOffset);
            }
            if (lockFor != null) {
                builder.lockFor(lockFor);
            }
            return builder.build();
        }
        return q;
    }

    /**
     * Visits a {@link HierarchicalQueryClause}.
     *
     * @param clause hierarchical query clause to transform
     * @return transformed clause, or the original instance if unchanged
     */
    @Override
    public Node visitHierarchicalQueryClause(HierarchicalQueryClause clause) {
        var startWith = apply(clause.startWith());
        var connectBy = apply(clause.connectBy());
        var orderSiblingsBy = apply(clause.orderSiblingsBy());
        if (startWith != clause.startWith()
            || connectBy != clause.connectBy()
            || orderSiblingsBy != clause.orderSiblingsBy()) {
            return HierarchicalQueryClause.of(startWith, connectBy, clause.noCycle(), orderSiblingsBy);
        }
        return clause;
    }

    /**
     * Visits a {@link CompositeQuery}, representing a set operation such as
     * {@code UNION}, {@code INTERSECT}, or {@code EXCEPT}.
     *
     * @param q the composite query being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitCompositeQuery(CompositeQuery q) {
        List<Query> terms = new ArrayList<>();
        boolean changed = apply(q.terms(), terms);
        var orderBy = apply(q.orderBy());
        changed |= orderBy != q.orderBy();
        var limitOffset = apply(q.limitOffset());
        changed |= limitOffset != q.limitOffset();
        if (changed) {
            return CompositeQuery.of(terms, q.ops(), orderBy, limitOffset);
        }
        return q;
    }

    /**
     * Visits a {@link WithQuery}, representing a common table expression (CTE)
     * introduced with the {@code WITH} clause.
     *
     * @param q the with query being visited
     * @return a result produced by the visitor
     */
    @Override
    public Node visitWithQuery(WithQuery q) {
        List<CteDef> ctes = new ArrayList<>();
        boolean changed = apply(q.ctes(), ctes);
        var body = apply(q.body());
        changed |= body != q.body();
        if (changed) {
            return WithQuery.of(ctes, body, q.recursive());
        }
        return q;
    }

    @Override
    public Node visitWhenThen(WhenThen w) {
        var when = apply(w.when());
        var then = apply(w.then());
        if (when != w.when() || then != w.then()) {
            return WhenThen.of(when, then);
        }
        return w;
    }

    @Override
    public Node visitCte(CteDef c) {
        var body = apply(c.body());
        if (body != c.body()) {
            return CteDef.of(c.name(), body, c.columnAliases(), c.materialization());
        }
        return c;
    }

    @Override
    public Node visitWindowDef(WindowDef w) {
        var spec = apply(w.spec());
        if (spec != w.spec()) {
            return WindowDef.of(w.name(), spec);
        }
        return w;
    }

    @Override
    public Node visitOverRef(OverSpec.Ref r) {
        return r;
    }

    @Override
    public Node visitOverDef(OverSpec.Def d) {
        var partitionBy = apply(d.partitionBy());
        var orderBy = apply(d.orderBy());
        var frame = apply(d.frame());
        if (partitionBy != d.partitionBy() || orderBy != d.orderBy() || frame != d.frame()) {
            if (d.baseWindow() == null) {
                return OverSpec.def(partitionBy, orderBy, frame, d.exclude());
            }
            return OverSpec.def(d.baseWindow(), orderBy, frame, d.exclude());
        }
        return d;
    }

    @Override
    public Node visitPartitionBy(PartitionBy p) {
        List<Expression> items = new ArrayList<>();
        if (apply(p.items(), items)) {
            return PartitionBy.of(items);
        }
        return p;
    }

    @Override
    public Node visitFrameSingle(FrameSpec.Single f) {
        var bound = apply(f.bound());
        if (bound != f.bound()) {
            return FrameSpec.single(f.unit(), bound);
        }
        return f;
    }

    @Override
    public Node visitFrameBetween(FrameSpec.Between f) {
        var start = apply(f.start());
        var end = apply(f.end());
        if (start != f.start() || end != f.end()) {
            return FrameSpec.between(f.unit(), start, end);
        }
        return f;
    }

    // bounds
    @Override
    public Node visitBoundUnboundedPreceding(BoundSpec.UnboundedPreceding b) {
        return b;
    }

    @Override
    public Node visitBoundPreceding(BoundSpec.Preceding b) {
        var expr = apply(b.expr());
        if (expr != b.expr()) {
            return BoundSpec.preceding(expr);
        }
        return b;
    }

    @Override
    public Node visitBoundCurrentRow(BoundSpec.CurrentRow b) {
        return b;
    }

    @Override
    public Node visitBoundFollowing(BoundSpec.Following b) {
        var expr = apply(b.expr());
        if (expr != b.expr()) {
            return BoundSpec.following(expr);
        }
        return b;
    }

    @Override
    public Node visitBoundUnboundedFollowing(BoundSpec.UnboundedFollowing b) {
        return b;
    }

    /**
     * Visits an {@link AddArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a binary addition
     * expression of the form {@code lhs + rhs}. Implementations may perform
     * processing, transformation, or traversal of the node and its operands.</p>
     *
     * @param expr the addition expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitAddArithmeticExpr(AddArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return AddArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }

    /**
     * Visits a {@link SubArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a binary subtraction
     * expression of the form {@code lhs - rhs}. Implementations may perform
     * processing, transformation, or traversal of the node and its operands.</p>
     *
     * @param expr the subtraction expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitSubArithmeticExpr(SubArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return SubArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }

    /**
     * Visits a {@link MulArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a binary multiplication
     * expression of the form {@code lhs * rhs}. Implementations may perform
     * processing, transformation, or traversal of the node and its operands.</p>
     *
     * @param expr the multiplication expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitMulArithmeticExpr(MulArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return MulArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }

    /**
     * Visits a {@link DivArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a binary division
     * expression of the form {@code lhs / rhs}. Implementations may perform
     * processing, transformation, or traversal of the node and its operands.</p>
     *
     * @param expr the division expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitDivArithmeticExpr(DivArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return DivArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }

    /**
     * Visits a {@link ModArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a binary modulo
     * expression of the form {@code lhs % rhs}. Implementations may perform
     * processing, transformation, or traversal of the node and its operands.
     * Note that the rendered SQL form of the modulo operator may vary by dialect.</p>
     *
     * @param expr the modulo expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitModArithmeticExpr(ModArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return ModArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }

    /**
     * Visits a {@link NegativeArithmeticExpr} node.
     *
     * <p>This method is invoked when the visitor encounters a unary negation
     * expression of the form {@code -expr}. Implementations may perform
     * processing, transformation, or traversal of the negated operand.</p>
     *
     * @param expr the negation expression being visited, never {@code null}
     * @return a visitor-defined result
     */
    @Override
    public Node visitNegativeArithmeticExpr(NegativeArithmeticExpr expr) {
        var e = apply(expr.expr());
        if (e != expr.expr()) {
            return NegativeArithmeticExpr.of(e);
        }
        return expr;
    }

    /**
     * Transforms a {@link DistinctSpec} node.
     *
     * <p>The default implementation performs an identity transformation and
     * returns the given instance unchanged.</p>
     *
     * <p>Subclasses may override this method to rewrite, replace, or normalize
     * DISTINCT specifications, including dialect-specific implementations
     * (for example, PostgreSQL {@code DISTINCT ON}).</p>
     *
     * <p>This method is typically invoked while transforming a {@link SelectQuery}
     * and before processing other SELECT components.</p>
     *
     * @param spec DISTINCT specification to transform
     * @return transformed {@link Node}; by default, the original {@code spec}
     */
    @Override
    public Node visitDistinctSpec(DistinctSpec spec) {
        return spec;
    }

    /**
     * Transforms a {@link BinaryOperatorExpr}.
     * <p>
     * The transformer is applied recursively to both the left and right operands.
     * If neither operand is changed by the transformation, the original
     * {@code BinaryOperatorExpr} instance is returned to preserve structural sharing.
     * <p>
     * If at least one operand changes, a new {@code BinaryOperatorExpr} is created
     * with the transformed operands and the same operator token.
     *
     * @param expr binary operator expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitBinaryOperatorExpr(BinaryOperatorExpr expr) {
        var left = apply(expr.left());
        var right = apply(expr.right());
        if (left == expr.left() && right == expr.right()) {
            return expr;
        }
        return BinaryOperatorExpr.of(left, expr.operator(), right);
    }

    /**
     * Transforms a {@link UnaryOperatorExpr}.
     * <p>
     * The transformer is applied recursively to the operand expression.
     * If the operand is not changed by the transformation, the original
     * {@code UnaryOperatorExpr} instance is returned to preserve structural sharing.
     * <p>
     * If the operand changes, a new {@code UnaryOperatorExpr} is created
     * with the transformed operand and the same operator token.
     *
     * @param expr unary operator expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitUnaryOperatorExpr(UnaryOperatorExpr expr) {
        var operand = apply(expr.expr());
        if (operand == expr.expr()) {
            return expr;
        }
        return UnaryOperatorExpr.of(expr.operator(), operand);
    }

    /**
     * Transforms a {@link CastExpr}.
     * <p>
     * The transformer is applied recursively to the operand expression.
     * If the operand is not changed by the transformation, the original
     * {@code CastExpr} instance is returned to preserve structural sharing.
     * <p>
     * If the operand changes, a new {@code CastExpr} is created with the transformed
     * operand and the same target type.
     *
     * @param expr cast expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitCastExpr(CastExpr expr) {
        var operand = apply(expr.expr());
        if (operand == expr.expr()) {
            return expr;
        }
        return CastExpr.of(operand, expr.type());
    }

    /**
     * Transforms a {@link ConcatExpr}.
     * <p>
     * The transformer is applied recursively to each concatenated expression.
     * If no arguments change, the original instance is returned to preserve structural sharing.
     *
     * @param expr concatenation expression being transformed
     * @return transformed concatenation expression, or the original instance if unchanged
     */
    @Override
    public Node visitConcatExpr(ConcatExpr expr) {
        List<Expression> args = new ArrayList<>(expr.args().size());
        boolean changed = apply(expr.args(), args);
        if (changed) {
            return ConcatExpr.of(args);
        }
        return expr;
    }

    /**
     * Transforms a {@link CollateExpr}.
     * <p>
     * The transformer is applied recursively to the operand expression.
     * If the operand is not changed by the transformation, the original
     * {@code CollateExpr} instance is returned to preserve structural sharing.
     * <p>
     * If the operand changes, a new {@code CollateExpr} is created with the transformed
     * operand and the same collation name.
     *
     * @param expr collate expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitCollateExpr(CollateExpr expr) {
        var operand = apply(expr.expr());
        if (operand == expr.expr()) {
            return expr;
        }
        return CollateExpr.of(operand, expr.collation());
    }

    /**
     * Transforms an {@link AtTimeZoneExpr}.
     * <p>
     * The transformer is applied recursively to both the timestamp and timezone expressions.
     * If neither expression is changed by the transformation, the original
     * {@code AtTimeZoneExpr} instance is returned to preserve structural sharing.
     * <p>
     * If at least one expression changes, a new {@code AtTimeZoneExpr} is created with
     * the transformed expressions.
     *
     * @param expr AT TIME ZONE expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitAtTimeZoneExpr(AtTimeZoneExpr expr) {
        var timestamp = apply(expr.timestamp());
        var timezone = apply(expr.timezone());
        if (timestamp == expr.timestamp() && timezone == expr.timezone()) {
            return expr;
        }
        return AtTimeZoneExpr.of(timestamp, timezone);
    }

    /**
     * Transforms an {@link ArrayExpr}.
     * <p>
     * The transformer is applied recursively to each element expression.
     * If no element is changed by the transformation, the original {@code ArrayExpr}
     * instance is returned to preserve structural sharing.
     * <p>
     * If at least one element changes, a new {@code ArrayExpr} is created with the
     * transformed element list.
     *
     * @param expr array constructor expression to transform
     * @return the original expression if unchanged, otherwise a new transformed instance
     */
    @Override
    public Node visitArrayExpr(ArrayExpr expr) {
        List<Expression> elements = new ArrayList<>();
        boolean changed = apply(expr.elements(), elements);
        if (changed) {
            return ArrayExpr.of(elements);
        }
        return expr;
    }

    /**
     * Visits an {@link ArraySubscriptExpr} and applies this visitor to its child expressions.
     *
     * <p>The base expression and the index expression are both visited recursively.
     * If either child expression is transformed as a result of visiting, a new
     * {@link ArraySubscriptExpr} instance is created with the updated children.</p>
     *
     * <p>If neither the base expression nor the index expression changes, the
     * original node instance is returned to preserve structural sharing and
     * avoid unnecessary object creation.</p>
     *
     * <p>This method performs a purely structural transformation and does not
     * enforce any semantic rules related to array indexing, such as bounds
     * checking or dimensionality validation.</p>
     *
     * @param expr the array subscript expression to visit
     * @return the original expression if unchanged, or a new transformed expression
     */
    @Override
    public Node visitArraySubscriptExpr(ArraySubscriptExpr expr) {
        var baseExpr = apply(expr.base());
        var index = apply(expr.index());
        if (baseExpr != expr.base() || index != expr.index()) {
            return ArraySubscriptExpr.of(baseExpr, index);
        }
        return expr;
    }

    /**
     * Visits an {@link ArraySliceExpr} and applies this transformer to its child expressions.
     *
     * <p>The base expression is always transformed. The optional {@code from} and {@code to}
     * bounds are transformed when present.</p>
     *
     * <p>If any child changes as a result of transformation, a new {@link ArraySliceExpr}
     * instance is created. Otherwise, the original node instance is returned to preserve
     * structural sharing and avoid unnecessary allocations.</p>
     *
     * <p>This method performs a structural transformation only and does not enforce
     * dialect-specific rules for array slicing.</p>
     *
     * @param expr the array slice expression to visit
     * @return the original expression if unchanged, or a new transformed expression
     */
    @Override
    public Node visitArraySliceExpr(ArraySliceExpr expr) {
        var baseExpr = apply(expr.base());
        var fromExpr = apply(expr.from().orElse(null));
        var toExpr = apply(expr.to().orElse(null));

        boolean changed = baseExpr != expr.base() || fromExpr != expr.from().orElse(null) || toExpr != expr.to().orElse(null);
        if (changed) {
            return ArraySliceExpr.of(baseExpr, fromExpr, toExpr);
        }
        return expr;
    }

    /**
     * Transforms a {@link TypeName} node.
     *
     * <p>The default transformation preserves the {@link TypeName} instance itself,
     * as type names are considered syntactic elements of the SQL AST.</p>
     *
     * <p>Any modifier expressions (for example in {@code varchar(10)} or
     * {@code numeric(10,2)}) are still visited to allow standard expression
     * transformations, such as literal parameterization or expression rewriting.</p>
     *
     * <p>Name tokens, array dimensions, and time zone clauses are not transformed.</p>
     *
     * @param typeName the type name node
     * @return the unchanged {@link TypeName} instance
     */
    @Override
    public Node visitTypeName(TypeName typeName) {
        List<Expression> modifiers = new ArrayList<>();
        boolean changed = apply(typeName.modifiers(), modifiers);
        if (changed) {
            return TypeName.of(typeName.qualifiedName(), typeName.keyword().orElse(null), modifiers, typeName.arrayDims(), typeName.timeZoneSpec());
        }
        return typeName;
    }

    /**
     * Visits a {@link RegexPredicate} and applies transformations to its
     * child expressions.
     *
     * <p>This method recursively transforms the value and pattern expressions
     * of the predicate. If either child expression is modified, a new
     * {@link RegexPredicate} instance is created with the transformed
     * components while preserving the original matching mode and negation
     * flag.</p>
     *
     * <p>If no changes are produced by the transformation, the original
     * predicate instance is returned.</p>
     *
     * @param p the regex predicate to visit
     * @return the transformed predicate, or the original instance if no
     * changes were applied
     */
    @Override
    public Node visitRegexPredicate(RegexPredicate p) {
        var value = apply(p.value());
        var pattern = apply(p.pattern());
        if (value != p.value() || pattern != p.pattern()) {
            return RegexPredicate.of(p.mode(), value, pattern, p.negated());
        }
        return p;
    }

    /**
     * Transforms an IS DISTINCT FROM / IS NOT DISTINCT FROM predicate.
     *
     * @param p the predicate node (must not be null).
     * @return the transformed node (never null).
     */
    @Override
    public Node visitIsDistinctFromPredicate(IsDistinctFromPredicate p) {
        var lhs = apply(p.lhs());
        var rhs = apply(p.rhs());
        if (lhs == p.lhs() && rhs == p.rhs()) {
            return p;
        }
        return IsDistinctFromPredicate.of(lhs, rhs, p.negated());
    }

    /**
     * Visits a {@link Lateral} during tree traversal.
     * <p>
     * The default implementation performs no transformation and returns {@code null},
     * indicating that the visitor does not modify or replace this node.
     * <p>
     * Subclasses may override this method to:
     * <ul>
     *   <li>Transform the wrapped {@link FromItem}</li>
     *   <li>Apply dialect-specific validation or rewriting</li>
     *   <li>Produce an alternative {@link Node} representation</li>
     * </ul>
     *
     * @param i the lateral FROM item being visited
     * @return a replacement {@link Node}, or {@code null} to indicate no change
     */
    @Override
    public Node visitLateral(Lateral i) {
        var inner = apply(i.inner());
        if (inner == i.inner()) {
            return i;
        }
        return Lateral.of(inner);
    }

    /**
     * Transforms a {@link TableVersionSpec}.
     *
     * @param spec table version selector
     * @return transformed selector, or the original instance if unchanged
     */
    @Override
    public Node visitTableVersionSpec(TableVersionSpec spec) {
        var value = apply(spec.value());
        var start = apply(spec.start());
        var end = apply(spec.end());
        if (value == spec.value() && start == spec.start() && end == spec.end()) {
            return spec;
        }
        return new TableVersionSpec.Impl(spec.kind(), value, start, end);
    }

    /**
     * Transforms a {@link TablePartitionSpec}.
     *
     * @param spec table partition specification
     * @return original spec
     */
    @Override
    public Node visitTablePartitionSpec(TablePartitionSpec spec) {
        return spec;
    }

    /**
     * Transforms a {@link TableSampleSpec}.
     *
     * @param sample table sample
     * @return transformed sample, or the original instance if unchanged
     */
    @Override
    public Node visitTableSampleSpec(TableSampleSpec sample) {
        var amount = apply(sample.amount());
        var seed = apply(sample.repeatableSeed());
        if (amount == sample.amount() && seed == sample.repeatableSeed()) {
            return sample;
        }
        return TableSampleSpec.of(sample.method(), sample.unit(), amount, seed);
    }

    /**
     * Visits a SELECT locking clause.
     *
     * @param clause locking clause node
     * @return transformed node if the transformation has been applied or an original node if nothing has changed.
     */
    @Override
    public Node visitLockingClause(LockingClause clause) {
        var waitSeconds = apply(clause.waitSeconds());
        if (waitSeconds != clause.waitSeconds()) {
            return LockingClause.of(clause.mode(), clause.ofTables(), clause.waitMode(), waitSeconds);
        }
        return clause;
    }

    /**
     * Transforms a {@link PowerArithmeticExpr} by recursively applying the
     * transformer to its operands.
     * <p>
     * A new expression instance is created only if either the base or the
     * exponent expression is transformed; otherwise, the original instance
     * is returned unchanged.
     *
     * @param expr the exponentiation expression to transform
     * @return the transformed expression or the original instance if no
     * changes were made
     */
    @Override
    public Node visitPowerArithmeticExpr(PowerArithmeticExpr expr) {
        var lhs = apply(expr.lhs());
        var rhs = apply(expr.rhs());
        if (lhs != expr.lhs() || rhs != expr.rhs()) {
            return PowerArithmeticExpr.of(lhs, rhs);
        }
        return expr;
    }
}
