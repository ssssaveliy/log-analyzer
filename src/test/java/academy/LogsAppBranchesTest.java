package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import logs.ConsoleOutputHandler;
import logs.Format;
import logs.Json;
import logs.LogsApp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogsAppBranchesTest {

    private LogsApp newApp(ConsoleOutputHandler out) {
        List<Format> formats = List.of(new Json());
        return new LogsApp(out, formats);
    }

    @Test
    @DisplayName("Запуск без аргументов возвращает код 2 (ветка opts.isEmpty)")
    void noArgumentsReturns2() {
        ConsoleOutputHandler out = new ConsoleOutputHandler();
        LogsApp app = newApp(out);

        int exitCode = app.run(new String[] {});

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("Неизвестный параметр приводит к коду 2 (ветка unsupported parameter)")
    void unsupportedParameterReturns2() {
        ConsoleOutputHandler out = new ConsoleOutputHandler();
        LogsApp app = newApp(out);

        int exitCode = app.run(new String[] {
            "-p", "file.txt",
            "-f", "json",
            "-o", "out.json",
            "--custom", "value"
        });

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("Неизвестный формат приводит к коду 2 (ветка format == null)")
    void unsupportedFormatReturns2() {
        ConsoleOutputHandler out = new ConsoleOutputHandler();
        LogsApp app = newApp(out);

        int exitCode = app.run(new String[] {
            "-p", "file.txt",
            "-f", "txt",
            "-o", "out.json"
        });

        assertEquals(2, exitCode);
    }
}
