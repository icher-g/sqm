package io.sqm.parser.postgresql;

import io.sqm.core.GroupedHintArg;
import io.sqm.core.HintArg;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

import static io.sqm.parser.spi.ParseResult.error;
import static io.sqm.parser.spi.ParseResult.ok;

/**
 * Parses a parenthesized group of pg_hint_plan arguments.
 */
public final class GroupedHintArgParser implements Parser<GroupedHintArg> {
    /**
     * Creates a pg_hint_plan group parser.
     */
    public GroupedHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<GroupedHintArg> parse(Cursor cursor, ParseContext context) {
        if (!context.capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            return error("pg_hint_plan comments are not supported by this dialect", cursor.fullPos());
        }
        int start = cursor.fullPos();
        cursor.expect("Expected '(' before pg_hint_plan argument group", TokenType.LPAREN);
        var args = parseItems(HintArg.class, cursor, context, TokenType.RPAREN);
        if (args.isError()) {
            return error(args);
        }
        if (args.value().isEmpty()) {
            return error("Expected a nonempty pg_hint_plan argument group", start);
        }
        cursor.expect("Expected ')' after pg_hint_plan argument group", TokenType.RPAREN);
        return ok(GroupedHintArg.of(args.value()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<GroupedHintArg> targetType() {
        return GroupedHintArg.class;
    }
}
