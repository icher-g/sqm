package io.sqm.render.defaults;

import io.sqm.core.Node;
import io.sqm.render.RenderResult;
import io.sqm.render.SqlText;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

import java.util.List;

/**
 * A default implementation of the {@link SqlWriter}. This implementation uses {@link StringBuilder} to keep the written SQL in memory.
 */
public class DefaultSqlWriter implements SqlWriter {

    private static final int INITIAL_SQL_CAPACITY = 70;

    private final StringBuilder sb = new StringBuilder(INITIAL_SQL_CAPACITY);
    private final RenderContext ctx;
    private final int indentSize;
    private int singleLine = 0;
    private int indentLevel = 0;
    private boolean atLineStart = true;

    /**
     * Creates a SQL writer with default indentation size.
     *
     * @param ctx render context.
     */
    public DefaultSqlWriter(RenderContext ctx) {
        this(ctx, 2);
    }

    /**
     * Creates a SQL writer with custom indentation size.
     *
     * @param ctx        render context.
     * @param indentSize spaces per indentation level.
     */
    public DefaultSqlWriter(RenderContext ctx, int indentSize) {
        this.ctx = ctx;
        this.indentSize = Math.max(0, indentSize);
    }

    @Override
    public SqlWriter append(String s) {
        if (s == null || s.isEmpty()) {
            return this;
        }
        writeWithIndentIfNeeded(s);
        return this;
    }

    @Override
    public <T extends Node> SqlWriter append(T node) {
        var r = ctx.dialect().renderers().requireFor(node);
        r.render(node, ctx, this);
        return this;
    }

    @Override
    public <T extends Node> SqlWriter append(Class<T> type, T node) {
        var r = ctx.dialect().renderers().require(type);
        r.render(node, ctx, this);
        return this;
    }

    @Override
    public void singleLine() {
        singleLine++;
    }

    @Override
    public void multiLine() {
        if (singleLine > 0) singleLine--;
    }

    @Override
    public SqlWriter space() {
        // no leading spaces at the start of a line
        if (atLineStart) return this;

        int len = sb.length();
        if (len == 0) return this;

        char last = sb.charAt(len - 1);
        if (!Character.isWhitespace(last)) {
            sb.append(' ');
        }
        return this;
    }

    @Override
    public SqlWriter newline() {
        if (singleLine == 0) {
            sb.append('\n');
            atLineStart = true;
        }
        else {
            space();
        }
        return this;
    }

    @Override
    public SqlWriter indent() {
        if (singleLine == 0) {
            indentLevel++;
        }
        return this;
    }

    @Override
    public SqlWriter outdent() {
        if (indentLevel > 0) indentLevel--;
        return this;
    }

    @Override
    public SqlText toText(List<Object> params) {
        return new RenderResult(sb.toString(), params);
    }

    // --- helpers ---

    private void writeWithIndentIfNeeded(String s) {
        if (atLineStart) {
            if (indentLevel > 0 && indentSize > 0) {
                int spaces = indentLevel * indentSize;
                var indent = " ".repeat(Math.max(0, spaces));
                sb.append(indent);
                s = s.replace("\n", "\n" + indent);
            }
            atLineStart = false;
        }
        sb.append(s);
    }
}
