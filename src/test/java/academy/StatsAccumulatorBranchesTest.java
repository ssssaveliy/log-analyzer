package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import logs.model.Statistics;
import logs.stats.StatsAccumulator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsAccumulatorBranchesTest {

    @Test
    @DisplayName("Пустой аккумулятор даёт статистику с 0 запросов")
    void emptyAccumulatorHasZeroRequests() {
        StatsAccumulator acc = new StatsAccumulator();
        acc.addFile("empty.log");

        Statistics stats = acc.buildStatistics();

        assertEquals(0L, stats.totalRequestsCount());
    }
}
