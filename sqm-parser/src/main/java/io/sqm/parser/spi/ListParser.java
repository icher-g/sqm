package io.sqm.parser.spi;

import io.sqm.core.Node;
import io.sqm.parser.core.Cursor;

import java.util.List;

/**
 * Parses a list of nodes with a shared syntax envelope.
 *
 * @param <T> element type
 */
public interface ListParser<T extends Node> {
    /**
     * Returns the element type used to register this parser.
     *
     * @return the element type
     */
    Class<T> elementType();

    /**
     * Parses a list from the current cursor position.
     *
     * @param cursor  cursor positioned at the start of the list
     * @param context parsing context
     * @return the parsed elements or a parse error
     */
    ParseResult<List<T>> parse(Cursor cursor, ParseContext context);
}
