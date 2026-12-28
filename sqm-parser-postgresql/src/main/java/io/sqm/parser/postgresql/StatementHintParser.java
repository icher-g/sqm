package io.sqm.parser.postgresql;

import io.sqm.core.HintArg;
import io.sqm.core.Identifier;
import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.postgresql.dialect.PostgresHintSyntax;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

import static io.sqm.parser.spi.ParseResult.error;
import static io.sqm.parser.spi.ParseResult.ok;

/**
 * Parses one hint within a PostgreSQL pg_hint_plan comment.
 */
public final class StatementHintParser implements Parser<StatementHint> {
    /**
     * Creates a pg_hint_plan statement hint parser.
     */
    public StatementHintParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<StatementHint> parse(Cursor cursor, ParseContext context) {
        if (!context.capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            return error("pg_hint_plan comments are not supported by this dialect", cursor.fullPos());
        }
        var name = cursor.expect("Expected pg_hint_plan hint name", token -> token.type() == TokenType.IDENT && !token.quotedIdentifier() && PostgresHintSyntax.isHintName(token.lexeme()));
        cursor.expect("Expected '(' before pg_hint_plan arguments", TokenType.LPAREN);
        var args = parseItems(HintArg.class, cursor, context, TokenType.RPAREN);
        if (args.isError()) {
            return error(args);
        }
        cursor.expect("Expected ')' after pg_hint_plan arguments", TokenType.RPAREN);
        return ok(StatementHint.of(Identifier.of(name.lexeme()), args.value()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> targetType() {
        return StatementHint.class;
    }

}
