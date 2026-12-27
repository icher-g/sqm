package io.sqm.validate.postgresql.rule;

import io.sqm.core.DeleteStatement;
import io.sqm.core.ExpressionHintArg;
import io.sqm.core.GroupedHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.IdentifierHintArg;
import io.sqm.core.InsertStatement;
import io.sqm.core.LiteralExpr;
import io.sqm.core.MergeStatement;
import io.sqm.core.SelectQuery;
import io.sqm.core.Statement;
import io.sqm.core.StatementHint;
import io.sqm.core.UpdateStatement;
import io.sqm.core.dialect.DialectCapabilities;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.postgresql.dialect.PostgresCapabilities;
import io.sqm.core.postgresql.dialect.PostgresHintSyntax;
import io.sqm.validate.api.ValidationProblem;
import io.sqm.validate.schema.internal.SchemaValidationContext;
import io.sqm.validate.schema.rule.SchemaValidationRule;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validates pg_hint_plan SELECT hints and rejects unsupported statement hints.
 */
public final class PostgresStatementHintValidationRule implements SchemaValidationRule<Statement> {
    private static final Pattern WORKER_COUNT = Pattern.compile("\\+?\\d+");
    private static final Pattern ROW_CORRECTION = Pattern.compile("[#+*-][+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?");

    private final DialectCapabilities capabilities;

    /**
     * Creates a PostgreSQL statement-hint validation rule.
     */
    public PostgresStatementHintValidationRule() {
        this(PostgresCapabilities.latest());
    }

    /**
     * Creates a PostgreSQL statement-hint validation rule.
     *
     * @param capabilities the configured PostgreSQL feature set
     */
    public PostgresStatementHintValidationRule(DialectCapabilities capabilities) {
        this.capabilities = capabilities;
    }

    @Override
    public Class<Statement> nodeType() {
        return Statement.class;
    }

    /**
     * Reports unknown hint names, invalid arguments, and unsupported hint placements.
     *
     * @param node statement to validate.
     * @param context validation context.
     */
    @Override
    public void validate(Statement node, SchemaValidationContext context) {
        if (node.hints().isEmpty()) {
            return;
        }
        if (node instanceof SelectQuery && capabilities.supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            for (var hint : node.hints()) {
                if (!isSupported(hint)) {
                    context.addProblem(
                        ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED,
                        "Unsupported pg_hint_plan hint or arguments: " + hint.name().value(),
                        hint,
                        "select.hint"
                    );
                }
            }
            return;
        }
        context.addProblem(
            ValidationProblem.Code.DIALECT_FEATURE_UNSUPPORTED,
            "PostgreSQL does not support native statement hints",
            node,
            clausePath(node)
        );
    }

    private static boolean isSupported(StatementHint hint) {
        if (hint.name().quoted() || !PostgresHintSyntax.isHintName(hint.name().value())) {
            return false;
        }
        var args = hint.args();
        var name = hint.name().value().toUpperCase(Locale.ROOT);
        if (name.equals("LEADING") && args.size() == 1 && args.getFirst() instanceof GroupedHintArg group) {
            return isJoinPair(group);
        }
        int size = args.size();
        boolean validCount = switch (name) {
            case "SEQSCAN", "TIDSCAN", "NOSEQSCAN", "NOTIDSCAN", "NOINDEXSCAN",
                 "NOINDEXONLYSCAN", "NOBITMAPSCAN" -> size == 1;
            case "INDEXSCAN", "INDEXONLYSCAN", "BITMAPSCAN",
                 "INDEXSCANREGEXP", "INDEXONLYSCANREGEXP", "BITMAPSCANREGEXP" -> size >= 1;
            case "DISABLEINDEX", "NESTLOOP", "HASHJOIN", "MERGEJOIN", "NONESTLOOP",
                 "NOHASHJOIN", "NOMERGEJOIN", "LEADING", "MEMOIZE", "NOMEMOIZE" -> size >= 2;
            case "ROWS" -> size >= 3;
            case "PARALLEL" -> size == 2 || size == 3;
            case "SET" -> size == 2;
            default -> false;
        };
        if (!validCount || !args.stream().allMatch(PostgresHintSyntax::isWord)) {
            return false;
        }
        return switch (name) {
            case "ROWS" -> ROW_CORRECTION.matcher(tokenText(args.getLast())).matches();
            case "PARALLEL" -> WORKER_COUNT.matcher(tokenText(args.get(1))).matches()
                && (size == 2 || "soft".equalsIgnoreCase(tokenText(args.getLast()))
                || "hard".equalsIgnoreCase(tokenText(args.getLast())));
            default -> true;
        };
    }

    private static boolean isJoinPair(GroupedHintArg group) {
        return group.args().size() == 2 && group.args().stream().allMatch(arg -> switch (arg) {
            case GroupedHintArg nested -> isJoinPair(nested);
            case IdentifierHintArg identifier -> PostgresHintSyntax.isWord(identifier);
            default -> false;
        });
    }

    private static String tokenText(HintArg arg) {
        return switch (arg) {
            case IdentifierHintArg identifier -> identifier.value().value();
            case ExpressionHintArg expression when expression.value() instanceof LiteralExpr literal -> literal.value().toString();
            default -> "";
        };
    }

    private static String clausePath(Statement statement) {
        if (statement instanceof SelectQuery) {
            return "select.hint";
        }
        if (statement instanceof InsertStatement) {
            return "insert.hint";
        }
        if (statement instanceof UpdateStatement) {
            return "update.hint";
        }
        if (statement instanceof DeleteStatement) {
            return "delete.hint";
        }
        if (statement instanceof MergeStatement) {
            return "merge.hint";
        }
        return "statement.hint";
    }
}
