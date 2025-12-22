package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import logs.io.LogFileResolver;
import logs.io.LogSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileResolverBranchesTest {

    @Test
    @DisplayName("Обычный путь к несуществующему файлу приводит к IllegalArgumentException")
    void nonExistingFileThrows() throws IOException {
        Path dir = Files.createTempDirectory("resolver-test-");
        Path missing = dir.resolve("no-such-file.txt");

        LogFileResolver resolver = new LogFileResolver();

        assertThrows(IllegalArgumentException.class, () -> resolver.resolve(missing.toString()));
    }

    @Test
    @DisplayName("Обычный путь к существующему .txt-файлу возвращает один LocalFileLogSource")
    void existingTxtFileReturnsSingleSource() throws IOException {
        Path dir = Files.createTempDirectory("resolver-test-");
        Path file = Files.createTempFile(dir, "access-", ".txt");

        LogFileResolver resolver = new LogFileResolver();
        List<LogSource> sources = resolver.resolve(file.toString());

        assertEquals(1, sources.size());
    }
}
