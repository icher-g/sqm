package io.sqm.parser.ansi;

import io.sqm.core.*;
import io.sqm.parser.*;
import io.sqm.parser.spi.ParsersRepository;

import static io.sqm.parser.core.TokenType.ARRAY;
import static io.sqm.parser.core.TokenType.CASE;
import static io.sqm.parser.core.TokenType.CAST;
import static io.sqm.parser.core.TokenType.COLLATE;
import static io.sqm.parser.core.TokenType.COLON;
import static io.sqm.parser.core.TokenType.DOLLAR;
import static io.sqm.parser.core.TokenType.FINAL;
import static io.sqm.parser.core.TokenType.FIRST;
import static io.sqm.parser.core.TokenType.IDENT;
import static io.sqm.parser.core.TokenType.LAST;
import static io.sqm.parser.core.TokenType.LBRACKET;
import static io.sqm.parser.core.TokenType.LPAREN;
import static io.sqm.parser.core.TokenType.NEXT;
import static io.sqm.parser.core.TokenType.PRIOR;
import static io.sqm.parser.core.TokenType.QMARK;
import static io.sqm.parser.core.TokenType.RUNNING;

/**
 * Entry point for ANSI parser registrations.
 */
public final class Parsers {

    private static final ParsersRepository defaultRepository = registerDefaults(new DefaultParsersRepository());

    private Parsers() {
    }

    /**
     * Returns the shared ANSI parsers repository.
     *
     * @return ANSI parsers repository
     */
    public static ParsersRepository ansi() {
        return defaultRepository;
    }

    /**
     * Returns a new ANSI parsers repository instance with default registrations.
     *
     * @return isolated ANSI parsers repository.
     */
    public static ParsersRepository ansiCopy() {
        return registerDefaults(new DefaultParsersRepository());
    }

    private static ParsersRepository registerDefaults(ParsersRepository r) {
        var atomicExprParser = new AtomicExprParser();
        var atomicPredicateParser = new AtomicPredicateParser();
        var atomicQueryParser = new AtomicQueryParser();
        var postfixExprParser = new PostfixExprParser(atomicExprParser);
        return r
            .register(new StatementSequenceParser())
            .register(new StatementParser())
            .register(new InsertStatementParser())
            .register(new UpdateStatementParser())
            .register(new DeleteStatementParser())
            .register(new MergeStatementParser())
            .register(new QueryParser())
            .register(new WithQueryParser())
            .register(new CompositeQueryParser(atomicQueryParser))
            .register(new SelectQueryParser())
            .register(new StatementHintParser())
            .register(new GroupedHintArgParser())
            .register(new IdentifierHintArgParser())
            .register(new QualifiedNameHintArgParser())
            .register(new ExpressionHintArgParser())
            .register(new HierarchicalQueryClauseParser())
            .register(new ModelClauseParser())
            .register(new MainModelParser())
            .register(new ReferenceModelParser())
            .register(new ModelColumnParser())
            .register(new ModelRulesParser())
            .register(new ModelRuleParser())
            .register(new IterationSpecParser())
            .register(new CellTargetParser())
            .register(new CellRefExprParser())
            .register(new CellAddressParser())
            .register(new CellSelectorParser())
            .register(new CellSelectorValueParser())
            .register(new CellSelectorConditionParser())
            .register(new CellForParser())
            .register(new CellForValuesParser())
            .register(new CellForRangeParser())
            .register(new ModelAggregateExprParser())
            .register(new CurrentDimensionExprParser())
            .register(new IterationNumberExprParser())
            .register(new PreviousModelValueExprParser())
            .register(new PresenceValueExprParser())
            .register(new CellPresentPredicateParser())
            .register(new IsAnyPredicateParser())
            .register(new CteDefParser())
            .register(new ExpressionParser())
            .register(new CaseExprParser())
            .register(new ConcatExprParser())
            .register(new SequenceValueExprParser())
            .register(new PriorExprParser())
            .register(new FunctionExprParser())
            .register(new PredicateParser())
            .register(new AssignmentParser())
            .register(new MergeActionParser())
            .register(new MergeClauseParser())
            .register(new MergeUpdateActionParser())
            .register(new MergeDeleteActionParser())
            .register(new MergeDoNothingActionParser())
            .register(new MergeInsertActionParser())
            .register(new ResultClauseParser())
            .register(new ExprResultItemParser())
            .register(new RelationResultTargetParser())
            .register(new OutputColumnExprParser())
            .register(new OutputStarResultItemParser())
            .register(new ValueSetParser())
            .register(new ColumnExprParser())
            .register(new LiteralExprParser())
            .register(new DateLiteralExprParser())
            .register(new TimeLiteralExprParser())
            .register(new TimestampLiteralExprParser())
            .register(new IntervalLiteralExprParser())
            .register(new BitStringLiteralExprParser())
            .register(new HexStringLiteralExprParser())
            .register(new EscapeStringLiteralExprParser())
            .register(new DollarStringLiteralExprParser())
            .register(new ExistsPredicateParser())
            .register(new NotPredicateParser(atomicPredicateParser))
            .register(new BetweenPredicateParser())
            .register(new IsNullPredicateParser())
            .register(new InPredicateParser())
            .register(new LikePredicateParser())
            .register(new AnyAllPredicateParser())
            .register(new AndPredicateParser())
            .register(new OrPredicateParser())
            .register(new ComparisonPredicateParser())
            .register(new UnaryPredicateParser())
            .register(new QueryExprParser())
            .register(new RowExprParser())
            .register(new RowListExprParser())
            .register(new SelectItemParser())
            .register(new ResultItemParser())
            .register(new StarSelectItemParser())
            .register(new StarResultItemParser())
            .register(new QualifiedStarSelectItemParser())
            .register(new QualifiedStarResultItemParser())
            .register(new ExprSelectItemParser())
            .register(new JoinParser())
            .register(new CrossJoinParser())
            .register(new NaturalJoinParser())
            .register(new UsingJoinParser())
            .register(new OnJoinParser())
            .register(new TableRefParser())
            .register(new PivotMeasureParser())
            .register(new PatternMeasureParser())
            .register(new RowsPerMatchParser())
            .register(new AfterMatchSkipParser())
            .register(new PatternSubsetParser())
            .register(new PatternDefinitionParser())
            .register(new MatchPatternParser())
            .register(new PatternVariableParser())
            .register(new PatternSequenceParser())
            .register(new PatternAlternationParser())
            .register(new PatternPermutationParser())
            .register(new PatternAnchorParser())
            .register(new EmptyPatternParser())
            .register(new PatternExclusionParser())
            .register(new QuantifiedPatternParser())
            .register(new PatternColumnExprParser())
            .register(new ClassifierExprParser())
            .register(new MatchNumberExprParser())
            .register(new PatternNavigationExprParser())
            .register(new PatternEvaluationExprParser())
            .register(new PivotValueParser())
            .register(new UnpivotInputParser())
            .register(new PivotTableParser())
            .register(new PatternRecognitionTableParser())
            .register(new UnpivotTableParser())
            .register(new SampledTableParser())
            .register(new QueryTableParser())
            .register(new ValuesTableParser())
            .register(new VariableTableParser())
            .register(new TableParser())
            .register(new GroupByParser())
            .register(new GroupingSetsParser())
            .register(new GroupingSetParser())
            .register(new RollupParser())
            .register(new CubeParser())
            .register(new GroupItemParser())
            .register(new SimpleGroupItemParser())
            .register(new OrderByParser())
            .register(new OrderItemParser())
            .register(new WhenThenParser())
            .register(new LimitOffsetParser())
            .register(new FuncExprArgParser())
            .register(new FuncStarArgParser())
            .register(new FunctionExprArgParser())
            .register(new BoundSpecParser())
            .register(new BoundSpecCurrentRowParser())
            .register(new BoundSpecPrecedingParser())
            .register(new BoundSpecFollowingParser())
            .register(new BoundSpecUnboundedFollowingParser())
            .register(new BoundSpecUnboundedPrecedingParser())
            .register(new FrameSpecParser())
            .register(new FrameSpecSingleParser())
            .register(new FrameSpecBetweenParser())
            .register(new OverSpecParser())
            .register(new OverSpecDefParser())
            .register(new OverSpecRefParser())
            .register(new PartitionByParser())
            .register(new WindowDefParser())
            .register(new ParamExprParser())
            .register(new AnonymousParamExprParser())
            .register(new NamedParamExprParser())
            .register(new OrdinalParamExprParser())
            .register(new ArithmeticExprParser())
            .register(new NegativeArithmeticExprParser())
            .register(new ModArithmeticExprParser())
            .register(new AddArithmeticExprParser())
            .register(new SubArithmeticExprParser())
            .register(new MulArithmeticExprParser())
            .register(new DivArithmeticExprParser())
            .register(new MultiplicativeArithmeticExprParser())
            .register(new AdditiveArithmeticExprParser())
            .register(new ArrayExprParser())
            .register(new BinaryOperatorExprParser())
            .register(new UnaryOperatorExprParser())
            .register(new CastExprParser())
            .register(new ArraySubscriptExprParser(atomicExprParser))
            .register(new ArraySliceExprParser(atomicExprParser))
            .register(new CollateExprParser(atomicExprParser))
            .register(new AtTimeZoneExprParser(atomicExprParser))
            .register(new TypeNameParser())
            .register(new RegexPredicateParser())
            .register(new IsDistinctFromPredicateParser())
            .register(new LateralParser())
            .register(new FunctionTableParser())
            .register(new JsonTableParser())
            .register(new LockingClauseParser())
            .register(new DistinctSpecParser())
            .register(new PowerArithmeticExprParser(postfixExprParser))
            .registerPostfixHints(CastExpr.class, CAST)
            .registerPostfixHints(ArraySubscriptExpr.class, LBRACKET)
            .registerPostfixHints(ArraySliceExpr.class, LBRACKET)
            .registerPostfixHints(CollateExpr.class, COLLATE)
            .registerPostfixHints(AtTimeZoneExpr.class, IDENT)
            .registerAtomicHints(CaseExpr.class, CASE)
            .registerAtomicHints(CastExpr.class, CAST)
            .registerAtomicHints(ArrayExpr.class, ARRAY)
            .registerAtomicHints(SequenceValueExpr.class, NEXT)
            .registerAtomicHints(PriorExpr.class, PRIOR)
            .registerAtomicHints(FunctionExpr.class, IDENT)
            .registerAtomicHints(AnonymousParamExpr.class, QMARK)
            .registerAtomicHints(NamedParamExpr.class, COLON)
            .registerAtomicHints(OrdinalParamExpr.class, DOLLAR)
            .registerAtomicHints(QueryExpr.class, LPAREN)
            .registerAtomicHints(RowExpr.class, LPAREN)
            .registerAtomicHints(PatternEvaluationExpr.class, RUNNING, FINAL)
            .registerAtomicHints(ClassifierExpr.class, IDENT)
            .registerAtomicHints(MatchNumberExpr.class, IDENT)
            .registerAtomicHints(PatternNavigationExpr.class, IDENT, FIRST, LAST, NEXT)
            .registerAtomicHints(PatternColumnExpr.class, IDENT);
    }
}

