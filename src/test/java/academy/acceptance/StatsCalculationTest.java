package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import logs.model.Statistics;
import logs.parser.LogParser;
import logs.parser.LogRecord;
import logs.stats.StatsAccumulator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsCalculationTest {

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() throws IOException {
        StatsAccumulator acc = new StatsAccumulator();

        Path base = Path.of("scripts/data/input/logs");
        List<String> files = List.of("part1.txt", "part2.txt");

        for (String name : files) {
            Path p = base.resolve(name);
            acc.addFile(p.getFileName().toString());

            try (BufferedReader reader = Files.newBufferedReader(p)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    LogRecord rec = LogParser.parse(line);
                    if (rec != null) {
                        acc.addRecord(rec);
                    }
                }
            }
        }

        Statistics stats = acc.buildStatistics();

        assertEquals(256L, stats.totalRequestsCount());
    }
}
