package io.sqm.render.mysql;

import io.sqm.render.spi.RenderContext;
import io.sqm.render.spi.SqlDialect;

/**
 * Identifies arguments rendered in a MySQL table index hint.
 */
record IndexHintRenderContext(SqlDialect dialect) implements RenderContext {
}
