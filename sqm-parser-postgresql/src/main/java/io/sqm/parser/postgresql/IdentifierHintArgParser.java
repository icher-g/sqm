package io.sqm.parser.postgresql;

import io.sqm.core.IdentifierHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;

/**
 * Preserves numeric pg_hint_plan arguments as words.
 */
public class IdentifierHintArgParser extends io.sqm.parser.ansi.IdentifierHintArgParser {
    /**
     * Creates a PostgreSQL hint word parser.
     */
    public IdentifierHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<IdentifierHintArg> parse(Cursor cursor, ParseContext context) {
        if (cursor.match(TokenType.NUMBER)) {
            return ParseResult.ok(IdentifierHintArg.of(toIdentifier(cursor.advance())));
        }
        return super.parse(cursor, context);
    }
}
