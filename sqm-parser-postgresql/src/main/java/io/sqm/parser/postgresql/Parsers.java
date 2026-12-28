package io.sqm.parser.postgresql;

import io.sqm.parser.spi.ParsersRepository;

/**
 * Registry entry point for PostgreSQL parser implementations.
 */
public class Parsers {

    private static final ParsersRepository defaultRepository = registerDefaults(io.sqm.parser.ansi.Parsers.ansiCopy());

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
            .register(new CastExprParser());
    }
}
