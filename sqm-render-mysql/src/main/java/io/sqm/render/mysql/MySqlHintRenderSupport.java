package io.sqm.render.mysql;

import io.sqm.core.StatementHint;
import io.sqm.core.TableHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.spi.RenderContext;

import java.util.List;

/**
 * Shared MySQL hint rendering helpers.
 */
final class MySqlHintRenderSupport {
    private MySqlHintRenderSupport() {
    }

    static void renderStatementHints(List<StatementHint> hints, RenderContext ctx, SqlWriter writer) {
        ctx.renderHints(hints, writer, retained -> {
            if (!ctx.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
                throw new UnsupportedDialectFeatureException("optimizer hint comments", ctx.dialect().name());
            }
            ctx.renderList(StatementHint.class, retained, writer);
        });
    }

    static boolean isIndexHint(TableHint hint) {
        return hint.name().value().matches("^(USE|IGNORE|FORCE)_INDEX(_FOR_(JOIN|ORDER_BY|GROUP_BY))?$");
    }

    static boolean isSqlServerLockHint(TableHint hint) {
        return switch (hint.name().value()) {
            case "NOLOCK", "UPDLOCK", "HOLDLOCK" -> true;
            default -> false;
        };
    }

    static String indexHintKeyword(TableHint hint) {
        var name = hint.name().value();
        if (name.startsWith("USE_")) {
            return "USE";
        }
        if (name.startsWith("IGNORE_")) {
            return "IGNORE";
        }
        if (name.startsWith("FORCE_")) {
            return "FORCE";
        }
        throw new IllegalArgumentException("Unsupported MySQL index hint " + name);
    }

    static String indexHintScope(TableHint hint) {
        return switch (hint.name().value()) {
            case "USE_INDEX_FOR_JOIN", "IGNORE_INDEX_FOR_JOIN", "FORCE_INDEX_FOR_JOIN" -> "JOIN";
            case "USE_INDEX_FOR_ORDER_BY", "IGNORE_INDEX_FOR_ORDER_BY", "FORCE_INDEX_FOR_ORDER_BY" -> "ORDER BY";
            case "USE_INDEX_FOR_GROUP_BY", "IGNORE_INDEX_FOR_GROUP_BY", "FORCE_INDEX_FOR_GROUP_BY" -> "GROUP BY";
            default -> null;
        };
    }

}
