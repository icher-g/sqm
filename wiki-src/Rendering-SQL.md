# Rendering SQL

Render SQM model nodes back to SQL text with dialect-aware rules.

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

Pass one or more `Renderer<?>` instances to `new PostgresDialect(customRenderers)`
to override renderers for that dialect instance. Use
`io.sqm.render.postgresql.Renderers.postgres(customRenderers)` when you need the
repository directly. Each custom repository starts with the PostgreSQL defaults.
If multiple renderers target the same node type, the last one takes precedence.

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

## Use Cases

- Query previews/debug logging
- SQL normalization
- Dialect migration testing

## Next

- [PostgreSQL Validation](PostgreSQL-Validation)
- [Integration Testing with Docker](Integration-Testing-with-Docker)
- [Parameters and Binding](Parameters-and-Binding)

