package io.sqm.parser.ansi;

import io.sqm.core.IdentifierHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.core.TokenType;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Parses an identifier-valued hint argument.
 */
public class IdentifierHintArgParser implements Parser<IdentifierHintArg> {
    /**
     * Creates a parser for an identifier-valued hint argument.
     */
    public IdentifierHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<IdentifierHintArg> parse(Cursor cursor, ParseContext context) {
        var token = cursor.expect("Expected hint argument", TokenType.IDENT);
        if (token.lexeme().isBlank()) {
            return ParseResult.error("Expected a nonempty hint argument", token.pos());
        }
        return ParseResult.ok(IdentifierHintArg.of(toIdentifier(token)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<IdentifierHintArg> targetType() {
        return IdentifierHintArg.class;
    }
}
