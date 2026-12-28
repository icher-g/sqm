package io.sqm.json.mixins;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.sqm.core.*;

/**
 * Jackson mixin root for SQM node polymorphism.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "kind")
@JsonSubTypes({
    @JsonSubTypes.Type(value = IsAnyPredicate.Impl.class, name = "is-any"),
    @JsonSubTypes.Type(value = ModelColumn.Impl.class, name = "model-column"),
    @JsonSubTypes.Type(value = CellRefExpr.Impl.class, name = "cell-ref-expr"),
    @JsonSubTypes.Type(value = CellTarget.Impl.class, name = "cell-target"),
    @JsonSubTypes.Type(value = ModelAggregateExpr.Impl.class, name = "model-aggregate-expr"),
    @JsonSubTypes.Type(value = CurrentDimensionExpr.Impl.class, name = "current-dimension-expr"),
    @JsonSubTypes.Type(value = IterationNumberExpr.Impl.class, name = "iteration-number-expr"),
    @JsonSubTypes.Type(value = PreviousModelValueExpr.Impl.class, name = "previous-model-value-expr"),
    @JsonSubTypes.Type(value = PresenceValueExpr.Impl.class, name = "presence-value-expr"),
    @JsonSubTypes.Type(value = CellPresentPredicate.Impl.class, name = "cell-present-predicate"),
    @JsonSubTypes.Type(value = IterationSpec.Impl.class, name = "iteration-spec"),
    @JsonSubTypes.Type(value = ModelRule.Impl.class, name = "model-rule"),
    @JsonSubTypes.Type(value = ModelRules.Impl.class, name = "model-rules"),
    @JsonSubTypes.Type(value = MainModel.Impl.class, name = "main-model"),
    @JsonSubTypes.Type(value = ReferenceModel.Impl.class, name = "reference-model"),
    @JsonSubTypes.Type(value = ModelClause.Impl.class, name = "model-clause"),
    @JsonSubTypes.Type(value = CellSelector.Value.class, name = "cell-selector-value"),
    @JsonSubTypes.Type(value = CellSelector.Condition.class, name = "cell-selector-condition"),
    @JsonSubTypes.Type(value = CellFor.Values.class, name = "cell-for-values"),
    @JsonSubTypes.Type(value = CellFor.Range.class, name = "cell-for-range"),
    @JsonSubTypes.Type(value = StatementSequence.Impl.class, name = "statementSequence"),
    @JsonSubTypes.Type(value = TypeName.Impl.class, name = "typeName"),
    @JsonSubTypes.Type(value = DistinctSpec.Impl.class, name = "distinctSpec"),
    @JsonSubTypes.Type(value = GroupBy.Impl.class, name = "groupBy"),
    @JsonSubTypes.Type(value = GroupItem.SimpleGroupItemImpl.class, name = "group"),
    @JsonSubTypes.Type(value = GroupItem.GroupingSetImpl.class, name = "groupingSet"),
    @JsonSubTypes.Type(value = GroupItem.GroupingSetsImpl.class, name = "groupingSets"),
    @JsonSubTypes.Type(value = GroupItem.RollupImpl.class, name = "rollup"),
    @JsonSubTypes.Type(value = GroupItem.CubeImpl.class, name = "cube"),
    @JsonSubTypes.Type(value = OrderBy.Impl.class, name = "orderBy"),
    @JsonSubTypes.Type(value = OrderItem.Impl.class, name = "order"),
    @JsonSubTypes.Type(value = CteDef.Impl.class, name = "cte"),
    @JsonSubTypes.Type(value = WhenThen.Impl.class, name = "whenThen"),
    @JsonSubTypes.Type(value = TopSpec.Impl.class, name = "topSpec"),
    @JsonSubTypes.Type(value = MergeClause.Impl.class, name = "mergeClause"),
    @JsonSubTypes.Type(value = MergeUpdateAction.Impl.class, name = "mergeUpdateAction"),
    @JsonSubTypes.Type(value = MergeDeleteAction.Impl.class, name = "mergeDeleteAction"),
    @JsonSubTypes.Type(value = MergeInsertAction.Impl.class, name = "mergeInsertAction"),
    @JsonSubTypes.Type(value = StatementHint.Impl.class, name = "statementHint"),
    @JsonSubTypes.Type(value = TableHint.Impl.class, name = "tableHint"),
    @JsonSubTypes.Type(value = IdentifierHintArg.Impl.class, name = "identifierHintArg"),
    @JsonSubTypes.Type(value = QualifiedNameHintArg.Impl.class, name = "qualifiedNameHintArg"),
    @JsonSubTypes.Type(value = ExpressionHintArg.Impl.class, name = "expressionHintArg"),
    @JsonSubTypes.Type(value = GroupedHintArg.Impl.class, name = "grouped_hint_arg"),
    @JsonSubTypes.Type(value = ResultClause.Impl.class, name = "resultClause"),
    @JsonSubTypes.Type(value = RelationResultTarget.Impl.class, name = "relationResultTarget"),
    @JsonSubTypes.Type(value = VariableResultTarget.Impl.class, name = "variableResultTarget"),
    @JsonSubTypes.Type(value = HierarchicalQueryClause.Impl.class, name = "hierarchicalQuery"),
    @JsonSubTypes.Type(value = PatternMeasure.Impl.class, name = "patternMeasure"),
    @JsonSubTypes.Type(value = PatternDefinition.Impl.class, name = "patternDefinition"),
    @JsonSubTypes.Type(value = PatternSubset.Impl.class, name = "patternSubset"),
    @JsonSubTypes.Type(value = RowsPerMatch.Impl.class, name = "rowsPerMatch"),
    @JsonSubTypes.Type(value = AfterMatchSkip.Impl.class, name = "afterMatchSkip"),
    @JsonSubTypes.Type(value = PivotMeasure.Impl.class, name = "pivotMeasure"),
    @JsonSubTypes.Type(value = PivotValue.Impl.class, name = "pivotValue"),
    @JsonSubTypes.Type(value = TableVersionSpec.Impl.class, name = "tableVersion"),
    @JsonSubTypes.Type(value = TablePartitionSpec.Impl.class, name = "tablePartition"),
    @JsonSubTypes.Type(value = TableSampleSpec.Impl.class, name = "tableSample"),
    @JsonSubTypes.Type(value = UnpivotInput.Impl.class, name = "unpivotInput"),
    @JsonSubTypes.Type(value = LimitOffset.Impl.class, name = "limitOffset"),
    @JsonSubTypes.Type(value = Assignment.Impl.class, name = "assignment"),
    @JsonSubTypes.Type(value = WindowDef.Impl.class, name = "window"),
    @JsonSubTypes.Type(value = PartitionBy.Impl.class, name = "partitionBy"),
    @JsonSubTypes.Type(value = LockingClause.Impl.class, name = "lockFor")
})
public abstract class NodeMixin extends CommonJsonMixin {

    /**
     * Creates node mixin metadata.
     */
    protected NodeMixin() {
    }
}
