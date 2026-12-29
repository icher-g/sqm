package io.sqm.parser.postgresql;

import io.sqm.core.CastExpr;
import io.sqm.core.FunctionExpr;
import io.sqm.core.SequenceValueExpr;
import io.sqm.parser.spi.ParsersRepository;

import static io.sqm.parser.ansi.Parsers.ansiCopy;
import static io.sqm.parser.core.TokenType.CAST;
import static io.sqm.parser.core.TokenType.DOUBLE_COLON;
import static io.sqm.parser.core.TokenType.IDENT;

/**
 * Registry entry point for PostgreSQL parser implementations.
 */
public class Parsers {

    private static final ParsersRepository defaultRepository = registerDefaults(ansiCopy());

    private Parsers() {
    }

    /**
     * Returns PostgreSQL parser repository with default parser registrations.
     *
     * @return PostgreSQL parser repository.
     */
    public static ParsersRepository postgres() {
        return defaultRepository;
    }

    private static ParsersRepository registerDefaults(ParsersRepository r) {
        return r
            .register(new SelectQueryParser())
            .register(new StatementHintParser())
            .registerListParser(new StatementHintListParser())
            .register(new HintArgParser())
            .register(new IdentifierHintArgParser())
            .register(new GroupedHintArgParser())
            .register(new CteDefParser())
            .register(new InsertStatementParser())
            .register(new UpdateStatementParser())
            .register(new DeleteStatementParser())
            .register(new MergeStatementParser())
            .register(new MergeClauseParser())
            .register(new MergeUpdateActionParser())
            .register(new MergeDeleteActionParser())
            .register(new MergeDoNothingActionParser())
            .register(new MergeInsertActionParser())
            .register(new AnyAllPredicateParser())
            .register(new FunctionExprParser())
            .register(new SequenceValueExprParser())
            .register(new ConcatExprParser())
            .register(new BinaryOperatorExprParser())
            .register(new CastExprParser())
            .registerPostfixHints(CastExpr.class, CAST, DOUBLE_COLON)
            .registerAtomicHints(CastExpr.class, CAST, DOUBLE_COLON)
            .registerAtomicHints(FunctionExpr.class, IDENT)
            .registerAtomicHints(SequenceValueExpr.class, IDENT);
    }
}
