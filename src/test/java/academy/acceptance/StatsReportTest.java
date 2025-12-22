package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import logs.format.Adoc;
import logs.format.Json;
import logs.format.MarkDown;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsReportTest {

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() {
        String name = new Json().name().toLowerCase(Locale.ROOT);
        assertEquals("json", name);
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() {
        String name = new MarkDown().name().toLowerCase(Locale.ROOT);
        assertEquals("markdown", name);
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() {
        String name = new Adoc().name().toLowerCase(Locale.ROOT);
        assertEquals("adoc", name);
    }
}
