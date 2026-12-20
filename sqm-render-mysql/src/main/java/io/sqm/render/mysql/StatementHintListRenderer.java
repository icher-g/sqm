package io.sqm.render.mysql;

import io.sqm.core.StatementHint;
import io.sqm.core.dialect.SqlFeature;
import io.sqm.core.dialect.UnsupportedDialectFeatureException;
import io.sqm.render.SqlWriter;
import io.sqm.render.ansi.StatementHintRenderer;
import io.sqm.render.defaults.DefaultSqlWriter;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.mysql.spi.MySqlOptimizerHintNormalizationPolicy;
import io.sqm.render.spi.ListRenderer;
import io.sqm.render.spi.RenderContext;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Renders retained MySQL statement hints in a single optimizer hint comment.
 */
public final class StatementHintListRenderer implements ListRenderer<StatementHint> {
    static final StatementHintListRenderer DEFAULT = new StatementHintListRenderer();
    private static final StatementHintRenderer DEFAULT_HINT_RENDERER = new StatementHintRenderer();

    /**
     * Creates a renderer for MySQL statement hint lists.
     */
    public StatementHintListRenderer() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<StatementHint> elementType() {
        return StatementHint.class;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(List<StatementHint> hints, RenderContext ctx, SqlWriter writer) {
        if (hints.isEmpty()) {
            return;
        }

        var dialect = ctx.dialect();
        if (!dialect.capabilities().supports(SqlFeature.OPTIMIZER_HINT_COMMENT)) {
            throw new UnsupportedDialectFeatureException("optimizer hint comments", dialect.name());
        }

        var normalization = dialect instanceof MySqlDialect mysql
            ? mysql.optimizerHintNormalizationPolicy()
            : MySqlOptimizerHintNormalizationPolicy.PASS_THROUGH;
        var body = hints.stream()
            .map(hint -> {
                var fragment = new DefaultSqlWriter(ctx);
                ctx.render(hint, fragment, DEFAULT_HINT_RENDERER);
                return normalization.normalize(fragment.toText(List.of()).sql());
            })
            .collect(Collectors.joining(" "));
        writer.space().append("/*+ ").append(body).append(" */");
    }
}
