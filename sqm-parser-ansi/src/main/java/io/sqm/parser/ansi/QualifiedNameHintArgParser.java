package io.sqm.parser.ansi;

import io.sqm.core.QualifiedNameHintArg;
import io.sqm.parser.core.Cursor;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.spi.Parser;

/**
 * Parses a qualified-name hint argument.
 */
public class QualifiedNameHintArgParser implements Parser<QualifiedNameHintArg> {
    /**
     * Creates a parser for a qualified-name hint argument.
     */
    public QualifiedNameHintArgParser() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParseResult<QualifiedNameHintArg> parse(Cursor cursor, ParseContext context) {
        return ParseResult.ok(QualifiedNameHintArg.of(parseQualifiedName(cursor)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<QualifiedNameHintArg> targetType() {
        return QualifiedNameHintArg.class;
    }
}
