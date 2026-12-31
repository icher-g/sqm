package io.sqm.parser.sqlserver;

import io.sqm.core.FunctionExpr;
import io.sqm.core.SequenceValueExpr;
import io.sqm.parser.PostfixExprParser;
import io.sqm.parser.spi.ParsersRepository;
import io.sqm.parser.ansi.PowerArithmeticExprParser;

import static io.sqm.parser.ansi.Parsers.ansiCopy;
import static io.sqm.parser.core.TokenType.IDENT;
import static io.sqm.parser.core.TokenType.NEXT;

/**
 * Registry entry point for SQL Server parser implementations.
 */
public final class Parsers {

    private static final ParsersRepository DEFAULT_REPOSITORY = registerDefaults(ansiCopy());

    private Parsers() {
    }

    /**
     * Returns SQL Server parser repository with default parser registrations.
     *
     * @return SQL Server parser repository.
     */
    public static ParsersRepository sqlServer() {
        return DEFAULT_REPOSITORY;
    }

    private static ParsersRepository registerDefaults(ParsersRepository repository) {
        var atomicExprParser = new AtomicExprParser();
        var postfixExprParser = new PostfixExprParser(atomicExprParser);
        return repository
            .register(new JoinParser())
            .register(new InsertStatementParser())
            .register(new UpdateStatementParser())
            .register(new DeleteStatementParser())
            .register(new MergeStatementParser())
            .register(new TableParser())
            .register(new MergeClauseParser())
            .register(new MergeUpdateActionParser())
            .register(new MergeDeleteActionParser())
            .register(new MergeDoNothingActionParser())
            .register(new MergeInsertActionParser())
            .register(new VariableTableParser())
            .register(new PivotMeasureParser())
            .register(new PivotValueParser())
            .register(new UnpivotInputParser())
            .register(new UnpivotTableParser())
            .register(new OutputColumnExprParser())
            .register(new OutputStarResultItemParser())
            .register(new FunctionExprParser())
            .register(new SequenceValueExprParser())
            .register(new LimitOffsetParser())
            .register(new PowerArithmeticExprParser(postfixExprParser))
            .register(new SelectQueryParser())
            .register(new CompositeQueryParser())
            .register(new ResultClauseParser())
            .register(new RelationResultTargetParser())
            .registerAtomicHints(FunctionExpr.class, IDENT)
            .registerAtomicHints(SequenceValueExpr.class, NEXT);
    }
}
