package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import logs.parser.ArgParser;
import logs.parser.Parsed;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ArgParserAdditionalTest {

    @Test
    @DisplayName("Краткий параметр с '=' корректно парсится")
    void shortOptionWithEqualsParsed() {
        Parsed parsed =
                ArgParser.parse(new String[] {"-p=scripts/data/input/logs/part1.txt", "-f=markdown", "-o=report.md"});

        assertEquals(
                "scripts/data/input/logs/part1.txt",
                parsed.options().get("path").getFirst());
    }

    @Test
    @DisplayName("Краткий параметр без значения приводит к ошибке")
    void shortOptionWithoutValueThrows() {
        assertThrows(IllegalArgumentException.class, () -> ArgParser.parse(new String[] {"-p"}));
    }

    @Test
    @DisplayName("Голый аргумент без предыдущего ключа вызывает Unexpected argument")
    void bareArgumentWithoutLastOptionThrows() {
        assertThrows(IllegalArgumentException.class, () -> ArgParser.parse(new String[] {"justWord"}));
    }

    @Test
    @DisplayName("Дополнительный путь после -p обрабатывается как второй path")
    void secondPathIsCollectedWhenLastOptionIsPath() {
        Parsed parsed = ArgParser.parse(new String[] {"-p", "file1.txt", "file2.txt", "-f", "json", "-o", "out.json"});

        assertEquals(2, parsed.options().get("path").size());
    }

    @Test
    @DisplayName("Опция вида '--=value' даёт Invalid option")
    void emptyLongKeyCausesInvalidOption() {
        assertThrows(IllegalArgumentException.class, () -> ArgParser.parse(new String[] {"--=value"}));
    }

    @Test
    @DisplayName("optStr возвращает empty, если первый элемент списка пустой")
    void optionalPathReturnsEmptyForBlankValue() {
        Map<String, List<String>> map = new HashMap<>();
        map.put("from", List.of(""));

        Optional<String> result = ArgParser.optionalPath(map, "from");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Отрицательное значение для --from корректно парсится (ветка isSignedIntToken)")
    void negativeNumberAsFromIsParsed() {
        Parsed parsed = ArgParser.parse(new String[] {
            "--from", "-5",
            "-p", "file.txt",
            "-f", "json",
            "-o", "out.json"
        });

        assertEquals("-5", parsed.options().get("from").getFirst());
    }
}
