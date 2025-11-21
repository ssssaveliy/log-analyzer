package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import logs.Adoc;
import logs.ConsoleOutputHandler;
import logs.Json;
import logs.LogsApp;
import logs.MarkDown;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

public class ArgumentValidationTest {

    private LogsApp newApp() {
        return new LogsApp(new ConsoleOutputHandler(), List.of(new Json(), new MarkDown(), new Adoc()));
    }

    private Path newTempOutputPath() throws IOException {
        Path dir = Files.createTempDirectory("logs-args-test-");
        return dir.resolve("result" + ".json");
    }

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() throws IOException {
        LogsApp app = newApp();
        Path out = newTempOutputPath();

        int code = app.run(new String[] {
            "--path", "this-file-definitely-does-not-exist.log",
            "--format", "json",
            "--output", out.toString()
        });

        assertEquals(2, code);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String format, String output) {
        LogsApp app = newApp();

        int code = app.run(new String[] {
            "--path", "scripts/data/input/logs/part1.txt",
            "--format", format,
            "--output", output
        });

        assertEquals(2, code);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        LogsApp app = newApp();

        Path dir = Files.createTempDirectory("logs-args-test-");
        Path out = Files.createTempFile(dir, "existing-", ".json");

        int code = app.run(new String[] {
            "--path", "scripts/data/input/logs/part1.txt",
            "--format", "json",
            "--output", out.toString()
        });

        assertEquals(2, code);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        LogsApp app = newApp();

        String[] args =
                switch (argument) {
                    case "--path", "-p" ->
                        new String[] {
                            "--format", "json",
                            "--output", "build/out.json"
                        };
                    case "--format", "-f" ->
                        new String[] {
                            "--path", "scripts/data/input/logs/part1.txt",
                            "--output", "build/out.json"
                        };
                    default ->
                        new String[] {
                            "--path", "scripts/data/input/logs/part1.txt",
                            "--format", "json"
                        };
                };

        int code = app.run(args);

        assertEquals(2, code);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        LogsApp app = newApp();

        int code = app.run(new String[] {
            "--path",
            "scripts/data/input/logs/part1.txt",
            "--format",
            "json",
            "--output",
            "build/out.json",
            argument,
            "someValue"
        });

        assertEquals(2, code);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() {
        LogsApp app = newApp();

        int code = app.run(new String[] {
            "--path", "scripts/data/input/logs/part1.txt",
            "--format", "json",
            "--output", "build/out.json",
            "--from", "2025-01-02",
            "--to", "2025-01-01"
        });

        assertEquals(2, code);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
