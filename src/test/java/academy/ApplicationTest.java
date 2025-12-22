package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import logs.output.ConsoleOutputHandler;
import logs.format.Json;
import logs.cli.LogsApp;
import logs.output.OutputHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ApplicationTest {

    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() throws IOException {
        OutputHandler out = new ConsoleOutputHandler();
        LogsApp app = new LogsApp(out);

        Path tempDir = Files.createTempDirectory("logs-app-test-");
        Path outPath = tempDir.resolve("result.json");

        int exitCode = app.run(new String[] {
            "--path", "scripts/data/input/logs/part1.txt",
            "--format", "json",
            "--output", outPath.toString()
        });

        assertEquals(0, exitCode);
    }
}
