package io.sqm.benchmarks;

import io.sqm.core.Statement;
import io.sqm.parser.ansi.AnsiSpecs;
import io.sqm.parser.core.Lexer;
import io.sqm.parser.core.Token;
import io.sqm.parser.mysql.spi.MySqlSpecs;
import io.sqm.parser.oracle.spi.OracleSpecs;
import io.sqm.parser.postgresql.spi.PostgresSpecs;
import io.sqm.parser.spi.ParseContext;
import io.sqm.parser.spi.ParseResult;
import io.sqm.parser.sqlserver.spi.SqlServerSpecs;
import io.sqm.render.SqlText;
import io.sqm.render.ansi.spi.AnsiDialect;
import io.sqm.render.mysql.spi.MySqlDialect;
import io.sqm.render.oracle.spi.OracleDialect;
import io.sqm.render.postgresql.spi.PostgresDialect;
import io.sqm.render.spi.RenderContext;
import io.sqm.render.sqlserver.spi.SqlServerDialect;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Measures steady-state SQL tokenization, parsing, and rendering.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Threads(1)
@Fork(2)
@Warmup(iterations = 4, time = 1)
@Measurement(iterations = 5, time = 1)
public class SqlBenchmark {

    /**
     * Dialect used by the parser and renderer.
     */
    public enum Dialect {
        /** ANSI. */
        ANSI,
        /** PostgreSQL. */
        POSTGRESQL,
        /** MySQL. */
        MYSQL,
        /** SQL Server. */
        SQLSERVER,
        /** Oracle. */
        ORACLE
    }

    /**
     * SQL workloads shared by every dialect.
     */
    public enum Workload {
        /** A small query with a simple filter. */
        SIMPLE("SELECT id, name FROM users WHERE id = 42"),
        /** A join, grouped aggregate, and compound filter. */
        JOIN_AGGREGATE("""
            SELECT u.region, COUNT(*) AS order_count, SUM(o.total) AS revenue
            FROM users u JOIN orders o ON o.user_id = u.id
            WHERE (o.total >= 100 OR u.region = 'west') AND o.status IN ('paid', 'shipped')
            GROUP BY u.region
            HAVING COUNT(*) > 5
            ORDER BY revenue DESC
            """),
        /** A CTE with a partitioned window function. */
        CTE_WINDOW("""
            WITH ranked AS (
                SELECT o.user_id, o.total,
                       ROW_NUMBER() OVER (PARTITION BY o.user_id ORDER BY o.total DESC) AS row_num
                FROM orders o
            )
            SELECT user_id, total FROM ranked WHERE row_num <= 3
            """),
        /** An update with arithmetic, strings, and a compound filter. */
        UPDATE("""
            UPDATE orders SET total = total + 10, status = 'review'
            WHERE status = 'pending' AND (total < 100 OR user_id IN (10, 20, 30))
            """),
        /** A customer revenue report with three CTEs, joins, aggregation, and window functions. */
        MULTI_CTE_REPORT("""
            WITH line_totals AS (
                SELECT oi.order_id, SUM(oi.quantity * oi.unit_price) AS gross_total,
                       SUM(CASE WHEN oi.discount > 0 THEN oi.quantity * oi.discount ELSE 0 END) AS discount_total
                FROM order_items oi
                GROUP BY oi.order_id
            ), customer_totals AS (
                SELECT c.customer_id, c.region_id, COUNT(o.order_id) AS order_count,
                       SUM(lt.gross_total - lt.discount_total) AS net_total
                FROM customers c
                JOIN orders o ON o.customer_id = c.customer_id
                JOIN line_totals lt ON lt.order_id = o.order_id
                WHERE o.status IN ('paid', 'shipped') AND o.order_year >= 2025
                GROUP BY c.customer_id, c.region_id
                HAVING SUM(lt.gross_total - lt.discount_total) > 100
            ), ranked_customers AS (
                SELECT ct.customer_id, ct.region_id, ct.order_count, ct.net_total,
                       DENSE_RANK() OVER (PARTITION BY ct.region_id ORDER BY ct.net_total DESC) AS rank_no,
                       SUM(ct.net_total) OVER (PARTITION BY ct.region_id) AS region_total
                FROM customer_totals ct
            )
            SELECT r.region_name, rc.customer_id, rc.order_count, rc.net_total,
                   CASE WHEN rc.region_total = 0 THEN 0 ELSE rc.net_total / rc.region_total END AS revenue_share
            FROM ranked_customers rc
            JOIN regions r ON r.region_id = rc.region_id
            WHERE rc.rank_no <= 10
            ORDER BY r.region_name, rc.rank_no, rc.customer_id
            """),
        /** Customer eligibility with scalar, correlated, and nested subqueries. */
        CORRELATED_SUBQUERIES("""
            SELECT c.customer_id, c.account_name,
                   (SELECT MAX(i.amount)
                    FROM invoices i
                    WHERE i.customer_id = c.customer_id AND i.status = 'paid') AS largest_invoice
            FROM customers c
            WHERE (c.status = 'active' OR c.tier IN ('gold', 'silver'))
              AND EXISTS (
                  SELECT 1
                  FROM orders o JOIN order_items oi ON oi.order_id = o.order_id
                  WHERE o.customer_id = c.customer_id AND o.status IN ('paid', 'shipped')
                    AND oi.unit_price * oi.quantity > 200
                    AND NOT EXISTS (
                        SELECT 1 FROM refunds rf
                        WHERE rf.order_id = o.order_id AND rf.status = 'completed'
                    )
              )
              AND c.customer_id IN (
                  SELECT a.customer_id FROM accounts a
                  WHERE a.balance > 0 OR a.credit_limit >= 5000
              )
              AND NOT EXISTS (
                  SELECT 1 FROM account_holds h
                  WHERE h.customer_id = c.customer_id AND h.released_at IS NULL
              )
            ORDER BY largest_invoice DESC, c.customer_id
            """),
        /** A payment reconciliation report with three UNION ALL branches, casts, and conditional aggregation. */
        UNION_REPORT("""
            WITH activity AS (
                SELECT cp.customer_id, CAST(cp.amount AS DECIMAL(18, 2)) AS net_amount, 'card' AS channel
                FROM card_payments cp
                JOIN merchant_accounts ma ON ma.merchant_id = cp.merchant_id
                WHERE cp.status = 'settled' AND ma.active_flag = 1
                UNION ALL
                SELECT bp.customer_id, CAST(bp.amount AS DECIMAL(18, 2)), 'bank'
                FROM bank_payments bp
                WHERE bp.status = 'settled' AND (bp.retry_count = 0 OR bp.verified_flag = 1)
                UNION ALL
                SELECT rf.customer_id, CAST(-rf.amount AS DECIMAL(18, 2)), 'refund'
                FROM refunds rf
                JOIN orders o ON o.order_id = rf.order_id
                WHERE rf.status = 'completed' AND o.order_year >= 2025
            ), totals AS (
                SELECT a.customer_id, COUNT(*) AS event_count,
                       SUM(a.net_amount) AS net_total,
                       SUM(CASE WHEN a.channel = 'refund' THEN a.net_amount ELSE 0 END) AS refund_total
                FROM activity a
                GROUP BY a.customer_id
            )
            SELECT c.customer_id, c.account_name, COALESCE(t.event_count, 0) AS event_count,
                   COALESCE(t.net_total, 0) AS net_total, COALESCE(t.refund_total, 0) AS refund_total
            FROM customers c
            LEFT JOIN totals t ON t.customer_id = c.customer_id
            WHERE (t.event_count >= 2 OR c.tier = 'gold') AND c.status = 'active'
            ORDER BY net_total DESC, c.customer_id
            """);

        private final String sql;

        Workload(String sql) {
            this.sql = sql;
        }
    }

    /** Dialect parameter. */
    @Param
    public Dialect dialect;

    /** Workload parameter. */
    @Param
    public Workload workload;

    private ParseContext parser;
    private RenderContext renderer;
    private Statement model;

    /**
     * Constructs a benchmark state for one worker thread.
     */
    public SqlBenchmark() {
    }

    /**
     * Creates reusable contexts and parses the fixed input once for the render benchmark.
     */
    @Setup
    public void setUp() {
        parser = ParseContext.of(switch (dialect) {
            case ANSI -> new AnsiSpecs();
            case POSTGRESQL -> new PostgresSpecs();
            case MYSQL -> new MySqlSpecs();
            case SQLSERVER -> new SqlServerSpecs();
            case ORACLE -> new OracleSpecs();
        });
        renderer = RenderContext.of(switch (dialect) {
            case ANSI -> new AnsiDialect();
            case POSTGRESQL -> new PostgresDialect();
            case MYSQL -> new MySqlDialect();
            case SQLSERVER -> new SqlServerDialect();
            case ORACLE -> new OracleDialect();
        });
        var parsed = parse();
        if (parsed.isError()) {
            throw new IllegalStateException(dialect + "/" + workload + ": " + parsed.errorMessage());
        }
        model = parsed.value();
    }

    /**
     * Tokenizes the input SQL with the same quoting rules as the full parser.
     *
     * @return the tokens, including the end-of-input token
     */
    @Benchmark
    public List<Token> lex() {
        return Lexer.lexAll(workload.sql, parser.identifierQuoting());
    }

    /**
     * Parses SQL to a statement using the top-level public API, including tokenization.
     *
     * @return the parse result
     */
    @Benchmark
    public ParseResult<? extends Statement> parse() {
        return parser.parse(Statement.class, workload.sql);
    }

    /**
     * Renders a prebuilt statement with the dialect's default inline options.
     *
     * @return the rendered SQL text
     */
    @Benchmark
    public SqlText render() {
        return renderer.render(model);
    }
}
