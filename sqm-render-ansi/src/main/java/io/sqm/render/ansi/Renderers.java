package io.sqm.render.ansi;

import io.sqm.render.QueryRenderer;
import io.sqm.render.RowValuesRenderer;
import io.sqm.render.StatementSequenceRenderer;
import io.sqm.render.StatementRenderer;
import io.sqm.render.repos.DefaultRenderersRepository;
import io.sqm.render.spi.Renderer;
import io.sqm.render.spi.RenderersRepository;

/**
 * Factory for ANSI renderers repository.
 */
public final class Renderers {

    private static RenderersRepository repository;

    private Renderers() {
    }

    /**
     * Returns a singleton ANSI renderers repository.
     *
     * @return ANSI renderers repository.
     */
    public static RenderersRepository ansi() {
        if (repository == null) {
            repository = registerDefaults(new DefaultRenderersRepository());
        }
        return repository;
    }

    /**
     * Returns a new ANSI renderers repository instance with default registrations.
     *
     * @return isolated ANSI renderers repository.
     */
    public static RenderersRepository ansiCopy() {
        return registerDefaults(new DefaultRenderersRepository());
    }

    /**
     * Creates an isolated ANSI renderer repository and applies the supplied overrides.
     *
     * @param renderers overrides applied after defaults, in registration order
     * @return the customized repository
     */
    public static RenderersRepository ansi(Renderer<?>... renderers) {
        var configured = ansiCopy();
        for (var renderer : renderers) {
            configured.register(renderer);
        }
        return configured;
    }

    private static RenderersRepository registerDefaults(RenderersRepository r) {
        return r
            .register(new StatementSequenceRenderer())
            .register(new StatementRenderer())
            .register(new QueryRenderer())
            .register(new RowValuesRenderer())
            .register(new AndPredicateRenderer())
            .register(new OrPredicateRenderer())
            .register(new AnyAllPredicateRenderer())
            .register(new BetweenPredicateRenderer())
            .register(new CaseExprRenderer())
            .register(new ColumnRefRenderer())
            .register(new ComparisonPredicateRenderer())
            .register(new CompositeQueryRenderer())
            .register(new CrossJoinRenderer())
            .register(new CteDefRenderer())
            .register(new ExistsPredicateRenderer())
            .register(new ExprSelectItemRenderer())
            .register(new AssignmentRenderer())
            .register(new ResultClauseRenderer())
            .register(new ExprResultItemRenderer())
            .register(new RelationResultTargetRenderer())
            .register(new OutputColumnExprRenderer())
            .register(new OutputStarResultItemRenderer())
            .register(new FunctionExprRenderer())
            .register(new SequenceValueExprRenderer())
            .register(new PriorExprRenderer())
            .register(new HierarchicalQueryClauseRenderer())
            .register(new ModelClauseRenderer())
            .register(new MainModelRenderer())
            .register(new ReferenceModelRenderer())
            .register(new ModelColumnRenderer())
            .register(new ModelRulesRenderer())
            .register(new ModelRuleRenderer())
            .register(new IterationSpecRenderer())
            .register(new CellTargetRenderer())
            .register(new CellRefExprRenderer())
            .register(new CellAddressRenderer())
            .register(new CellSelectorRenderer())
            .register(new CellSelectorValueRenderer())
            .register(new CellSelectorConditionRenderer())
            .register(new CellForRenderer())
            .register(new CellForValuesRenderer())
            .register(new CellForRangeRenderer())
            .register(new ModelAggregateExprRenderer())
            .register(new CurrentDimensionExprRenderer())
            .register(new IterationNumberExprRenderer())
            .register(new PreviousModelValueExprRenderer())
            .register(new PresenceValueExprRenderer())
            .register(new CellPresentPredicateRenderer())
            .register(new IsAnyPredicateRenderer())
            .register(new GroupByRenderer())
            .register(new GroupingSetsRenderer())
            .register(new GroupingSetRenderer())
            .register(new RollupRenderer())
            .register(new CubeRenderer())
            .register(new GroupItemRenderer())
            .register(new InPredicateRenderer())
            .register(new IsNullPredicateRenderer())
            .register(new LikePredicateRenderer())
            .register(new LiteralExprRenderer())
            .register(new DateLiteralExprRenderer())
            .register(new TimeLiteralExprRenderer())
            .register(new TimestampLiteralExprRenderer())
            .register(new IntervalLiteralExprRenderer())
            .register(new BitStringLiteralExprRenderer())
            .register(new HexStringLiteralExprRenderer())
            .register(new EscapeStringLiteralExprRenderer())
            .register(new DollarStringLiteralExprRenderer())
            .register(new NaturalJoinRenderer())
            .register(new NotPredicateRenderer())
            .register(new OnJoinRenderer())
            .register(new OrderByRenderer())
            .register(new OrderItemRenderer())
            .register(new QualifiedStarSelectItemRenderer())
            .register(new QualifiedStarResultItemRenderer())
            .register(new QueryExprRenderer())
            .register(new QueryTableRenderer())
            .register(new VariableTableRenderer())
            .register(new PivotMeasureRenderer())
            .register(new PatternMeasureRenderer())
            .register(new RowsPerMatchRenderer())
            .register(new AfterMatchSkipRenderer())
            .register(new PatternSubsetRenderer())
            .register(new PatternDefinitionRenderer())
            .register(new MatchPatternRenderer())
            .register(new PatternVariableRenderer())
            .register(new PatternSequenceRenderer())
            .register(new PatternAlternationRenderer())
            .register(new PatternPermutationRenderer())
            .register(new PatternAnchorRenderer())
            .register(new EmptyPatternRenderer())
            .register(new PatternExclusionRenderer())
            .register(new QuantifiedPatternRenderer())
            .register(new PatternColumnExprRenderer())
            .register(new ClassifierExprRenderer())
            .register(new MatchNumberExprRenderer())
            .register(new PatternNavigationExprRenderer())
            .register(new PatternEvaluationExprRenderer())
            .register(new PivotValueRenderer())
            .register(new UnpivotInputRenderer())
            .register(new PivotTableRenderer())
            .register(new PatternRecognitionTableRenderer())
            .register(new UnpivotTableRenderer())
            .register(new RowExprRenderer())
            .register(new RowListExprRenderer())
            .register(new SelectQueryRenderer())
            .register(new InsertStatementRenderer())
            .register(new UpdateStatementRenderer())
            .register(new DeleteStatementRenderer())
            .register(new MergeStatementRenderer())
            .register(new MergeClauseRenderer())
            .register(new MergeUpdateActionRenderer())
            .register(new MergeDeleteActionRenderer())
            .register(new MergeDoNothingActionRenderer())
            .register(new MergeInsertActionRenderer())
            .register(new StarSelectItemRenderer())
            .register(new StarResultItemRenderer())
            .register(new TableRenderer())
            .register(new StatementHintRenderer())
            .register(new GroupedHintArgRenderer())
            .register(new IdentifierHintArgRenderer())
            .register(new QualifiedNameHintArgRenderer())
            .register(new ExpressionHintArgRenderer())
            .register(new TableHintRenderer())
            .register(new SampledTableRenderer())
            .register(new UsingJoinRenderer())
            .register(new ValuesTableRenderer())
            .register(new WhenThenRenderer())
            .register(new WithQueryRenderer())
            .register(new FuncExprArgRenderer())
            .register(new FuncStarArgRenderer())
            .register(new WindowDefRenderer())
            .register(new OverSpecDefRenderer())
            .register(new PartitionByRenderer())
            .register(new FrameSpecSingleRenderer())
            .register(new FrameSpecBetweenRenderer())
            .register(new OverSpecRefRenderer())
            .register(new BoundSpecUnboundedPrecedingRenderer())
            .register(new BoundSpecPrecedingRenderer())
            .register(new BoundSpecCurrentRowRenderer())
            .register(new BoundSpecFollowingRenderer())
            .register(new BoundSpecUnboundedFollowingRenderer())
            .register(new NamedParamExprRenderer())
            .register(new OrdinalParamExprRenderer())
            .register(new AnonymousParamExprRenderer())
            .register(new AddArithmeticExprRenderer())
            .register(new DivArithmeticExprRenderer())
            .register(new MulArithmeticExprRenderer())
            .register(new SubArithmeticExprRenderer())
            .register(new ModArithmeticExprRenderer())
            .register(new NegativeArithmeticExprRenderer())
            .register(new BinaryOperatorExprRenderer())
            .register(new UnaryOperatorExprRenderer())
            .register(new CastExprRenderer())
            .register(new ConcatExprRenderer())
            .register(new CollateExprRenderer())
            .register(new AtTimeZoneExprRenderer())
            .register(new ArrayExprRenderer())
            .register(new LimitOffsetRenderer())
            .register(new TypeNameRenderer())
            .register(new RegexPredicateRenderer())
            .register(new IsDistinctFromPredicateRenderer())
            .register(new LateralRenderer())
            .register(new FunctionTableRenderer())
            .register(new JsonTableRenderer())
            .register(new LockingClauseRenderer())
            .register(new DistinctSpecRenderer())
            .register(new ArraySubscriptExprRenderer())
            .register(new ArraySliceExprRenderer())
            .register(new UnaryPredicateRenderer())
            .register(new PowerArithmeticExprRenderer());
    }
}
