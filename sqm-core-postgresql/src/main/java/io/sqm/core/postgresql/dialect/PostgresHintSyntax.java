package io.sqm.core.postgresql.dialect;

import io.sqm.core.*;

import java.util.regex.Pattern;

/**
 * Structural checks for PostgreSQL pg_hint_plan hints.
 */
public final class PostgresHintSyntax {
    private static final Pattern NAME = Pattern.compile("[A-Za-z][A-Za-z0-9_]*");
    private static final Pattern WORD = Pattern.compile("[^\\s()\"]+");
    private static final Pattern NUMBER = Pattern.compile("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?");

    private PostgresHintSyntax() {
    }

    /**
     * Checks whether text can be used as an unquoted hint name in a comment.
     *
     * @param text hint name
     * @return whether the name has valid lexical syntax
     */
    public static boolean isHintName(String text) {
        return NAME.matcher(text).matches();
    }

    /**
     * Checks whether a hint argument can be rendered as a single comment token.
     *
     * @param arg hint argument
     * @return whether the argument can be rendered as one token
     */
    public static boolean isWord(HintArg arg) {
        if (arg instanceof IdentifierHintArg identifier) {
            var value = identifier.value();
            var text = value.value();
            return !text.contains("/*") && !text.contains("*/") && text.indexOf('\0') < 0
                && (value.quoteStyle() == QuoteStyle.DOUBLE_QUOTE || value.quoteStyle() == QuoteStyle.NONE && WORD.matcher(text).matches());
        }
        return arg instanceof ExpressionHintArg expression && expression.value() instanceof LiteralExpr literal
            && (literal.value() instanceof Boolean || literal.value() instanceof Number number && NUMBER.matcher(number.toString()).matches());
    }
}
