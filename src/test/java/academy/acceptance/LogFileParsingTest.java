package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import logs.io.LogFileResolver;
import logs.io.LogSource;
import logs.io.UrlLogSource;
import logs.parser.LogParser;
import logs.parser.LogRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileParsingTest {

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        Path path = Path.of("scripts/data/input/logs/part1.txt");

        int parsed = 0;
        int total = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                total++;
                if (LogParser.parse(line) != null) {
                    parsed++;
                }
            }
        }

        assertTrue(parsed > 0 && parsed <= total);
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() throws IOException {
        LogFileResolver resolver = new LogFileResolver();

        List<LogSource> sources = resolver.resolve("http://example.com/access.log");

        assertInstanceOf(UrlLogSource.class, sources.getFirst());
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        Path path = Path.of("scripts/data/input/logs/part1.txt");

        LocalDate from = LocalDate.of(2015, 5, 17);
        LocalDate to = LocalDate.of(2015, 5, 17);

        int passed = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                LogRecord rec = LogParser.parse(line);
                if (rec == null) {
                    continue;
                }
                LocalDate d = rec.dateTime().toLocalDate();
                if (!d.isBefore(from) && !d.isAfter(to)) {
                    passed++;
                }
            }
        }

        assertTrue(passed > 0);
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        Path path = Path.of("scripts/data/input/logs/part2.txt");

        int parsed = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (LogParser.parse(line) != null) {
                    parsed++;
                }
            }
        }

        assertTrue(parsed > 0);
    }
}
