package io.sqm.render.oracle;

import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.StatementHintRenderer;
import io.sqm.render.spi.RenderContext;

import java.util.List;

/**
 * Renders Oracle optimizer-hint comments.
 */
final class OracleHintRenderSupport {
    private static final StatementHintRenderer DEFAULT_HINT_RENDERER = new StatementHintRenderer();

    private OracleHintRenderSupport() {
    }

    static void renderStatementHints(List<StatementHint> hints, String featureName, RenderContext ctx, SqlWriter w) {
        ctx.renderHints(hints, w, nativeHints -> {
            if (!ctx.dialect().capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
                throw new UnsupportedDialectFeatureException(featureName, ctx.dialect().name());
            }

            w.space().append("/*+ ");
            for (int index = 0; index < nativeHints.size(); index++) {
                if (index > 0) {
                    w.space();
                }
                ctx.render(nativeHints.get(index), w, DEFAULT_HINT_RENDERER);
            }
            w.append(" */");
        });
    }

}
