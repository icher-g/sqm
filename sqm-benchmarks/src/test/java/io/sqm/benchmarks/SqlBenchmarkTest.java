package io.sqm.benchmarks;

import io.sqm.parser.core.TokenType;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlBenchmarkTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void benchmarkInputsParseAndRender(SqlBenchmark benchmark) {
        benchmark.setUp();

        var tokens = benchmark.lex();
        assertTrue(tokens.size() > 1);
        assertEquals(TokenType.EOF, tokens.getLast().type());
        var result = benchmark.parse();
        assertTrue(result.ok(), result.errorMessage());
        assertFalse(benchmark.render().sql().isBlank());
    }

    private static Stream<Named<SqlBenchmark>> cases() {
        return Arrays.stream(SqlBenchmark.Dialect.values())
            .flatMap(dialect -> Arrays.stream(SqlBenchmark.Workload.values())
                .map(workload -> {
                    var benchmark = new SqlBenchmark();
                    benchmark.dialect = dialect;
                    benchmark.workload = workload;
                    return Named.of(dialect + "/" + workload, benchmark);
                }));
    }
}
