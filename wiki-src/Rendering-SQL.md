# Rendering SQL

Render SQM model nodes back to SQL text with dialect-aware rules.

## Renderer overrides

Pass `Renderer<?>` overrides to any built-in dialect constructor. The dialect
creates an isolated repository, registers its defaults, and then applies your
overrides in order. The last registration for a node type takes precedence.

```java
var context = RenderContext.of(new SqlServerDialect(customRenderer));
var repository = io.sqm.render.sqlserver.Renderers.sqlServer(customRenderer);
```

Use `Renderers.ansi(...)`, `mysql(...)`, `postgres(...)`, `oracle(...)`, or
`sqlServer(...)` from the corresponding dialect package when you need the
repository directly.

## ANSI Rendering

```java
var renderCtx = RenderContext.of(new AnsiDialect());
var sql = renderCtx.render(query).sql();
```

## PostgreSQL Rendering

```java
var renderCtx = RenderContext.of(new PostgresDialect());
var sql = renderCtx.render(query).sql();
```

## Oracle Rendering

For Oracle:

```java
var oracleSql = RenderContext.of(new OracleDialect()).render(query).sql();
```

See [Oracle Dialect](Oracle-Dialect) for pagination, aliases, MODEL, and pattern
recognition, and [Parameters and Binding](Parameters-and-Binding) for literal
parameterization and bind output.

## Behavior

- Renderers only emit syntax supported by their dialect.
- Unsupported dialect features should be rejected, not silently rewritten.

## Statement and table hints

Register a `HintRenderer<StatementHint>` or `HintRenderer<TableHint>` to choose
the output for each hint at its statement or table hint list. A regular registered
`Renderer` can also override the native SQL for a retained hint.

```java
import io.sqm.render.ansi.StatementHintRenderer;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.spi.HintRenderDecision;
import io.sqm.render.spi.HintRenderer;
import io.sqm.render.spi.RenderContext;

var hintRenderer = HintRenderer.withDecision(new StatementHintRenderer(), hint -> switch (hint.name().value()) {
    case "MAX_EXECUTION_TIME" -> new HintRenderDecision.Comment("execution time hint removed");
    case "BKA" -> HintRenderDecision.Action.OMIT;
    default -> HintRenderDecision.Action.NATIVE;
});
var sql = RenderContext.of(new MySqlDialect(hintRenderer)).render(query).sql();
```

Native hints keep their dialect grouping and order. Replacement comments follow
that group at the same hint-list location. An empty native list emits no wrapper.
Supply the comment text without `/*` or `*/`. In bind mode, hint arguments stay
inline and contribute no bind values.

MySQL and PostgreSQL register a `ListRenderer<StatementHint>` that writes the
retained statement hints in a single optimizer hint comment. Each list renderer
uses the registered node renderer for individual hints. Custom repositories
provide the list handler with `registerListRenderer(...)`. The render context
writes replacement comments separately.

Hint renderers delegate their arguments to registered node renderers. Custom
repositories can override argument rendering for identifiers, qualified names,
expressions, or grouped arguments.

## Use Cases

- Query previews/debug logging
- SQL normalization
- Dialect migration testing

## Next

- [PostgreSQL Validation](PostgreSQL-Validation)
- [Integration Testing with Docker](Integration-Testing-with-Docker)
- [Parameters and Binding](Parameters-and-Binding)

