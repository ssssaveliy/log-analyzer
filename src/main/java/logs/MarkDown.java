package logs;

import java.io.IOException;
import java.io.Writer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class MarkDown implements Format {

    private static final DateTimeFormatter OUTPUT_DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT);

    @Override
    public String name() {
        return "markdown";
    }

    @Override
    public void write(Statistics statistics, Writer writer) throws IOException {
        writer.write("# Отчёт по логам NGINX\n\n");

        writer.write("## Общая статистика\n\n");
        writer.write("|        Метрика        |     Значение |\n");
        writer.write("|:---------------------:|-------------:|\n");

        writer.write(String.format(
                Locale.ROOT, "|       Файл(-ы)        | `%s` |%n", String.join("`, `", statistics.files())));

        String startDate = formatBoundaryDate(statistics.requestsPerDate(), statistics.filterFromIso(), true);
        String endDate = formatBoundaryDate(statistics.requestsPerDate(), statistics.filterToIso(), false);

        writer.write(String.format(Locale.ROOT, "|    Начальная дата     | %s |%n", startDate));
        writer.write(String.format(Locale.ROOT, "|     Конечная дата     | %s |%n", endDate));

        writer.write(String.format(Locale.ROOT, "|  Количество запросов  | %d |%n", statistics.totalRequestsCount()));

        ResponseSizeStats responseSizeStats = statistics.responseSizeInBytes();

        writer.write(String.format(Locale.ROOT, "| Средний размер ответа | %fb |%n", responseSizeStats.averageBytes()));

        writer.write(String.format(Locale.ROOT, "|  Макс. размер ответа  | %fb |%n", responseSizeStats.maxBytes()));

        writer.write(String.format(Locale.ROOT, "|  95p размера ответа   | %fb |%n%n", responseSizeStats.p95Bytes()));

        writer.write("## Запрашиваемые ресурсы (топ-10)\n\n");
        writer.write("|     Ресурс      | Количество |\n");
        writer.write("|:---------------:|-----------:|\n");
        for (ResourceStat resourceStat : statistics.resources()) {
            writer.write(String.format(
                    Locale.ROOT, "| `%s` | %d |%n", resourceStat.resource(), resourceStat.totalRequestsCount()));
        }
        writer.write("\n");

        writer.write("## Коды ответа\n\n");
        writer.write("| Код |          Имя          | Количество |\n");
        writer.write("|:---:|:---------------------:|-----------:|\n");
        for (ResponseCodeStat responseCodeStat : statistics.responseCodes()) {
            writer.write(String.format(
                    Locale.ROOT,
                    "| %d | %s | %d |%n",
                    responseCodeStat.code(),
                    responseCodeStat.name(),
                    responseCodeStat.totalResponsesCount()));
        }
        writer.write("\n");

        if (!statistics.requestsPerDate().isEmpty()) {
            writer.write("## Распределение запросов по датам\n\n");
            writer.write("|    Дата    | День недели | Кол-во |   Доля, % |\n");
            writer.write("|:----------:|:-----------:|-------:|----------:|\n");
            for (RequestPerDateStat requestPerDateStat : statistics.requestsPerDate()) {
                writer.write(String.format(
                        Locale.ROOT,
                        "| %s | %s | %d | %.2f |%n",
                        requestPerDateStat.date(),
                        requestPerDateStat.weekday(),
                        requestPerDateStat.totalRequestsCount(),
                        requestPerDateStat.totalRequestsPercentage()));
            }
            writer.write("\n");
        }

        if (!statistics.uniqueProtocols().isEmpty()) {
            writer.write("## Используемые протоколы\n\n");
            writer.write("`" + String.join("`, `", statistics.uniqueProtocols()) + "`\n");
        }
    }

    private String formatBoundaryDate(List<RequestPerDateStat> perDate, String cliIso, boolean start) {
        if (cliIso != null && !cliIso.isBlank()) {
            try {
                LocalDate d = LocalDate.parse(cliIso);
                return d.format(OUTPUT_DATE_FMT);
            } catch (DateTimeParseException e) {
                return cliIso;
            }
        }

        if (perDate != null && !perDate.isEmpty()) {
            String iso = start ? perDate.getFirst().date() : perDate.getLast().date();
            try {
                LocalDate localDate = LocalDate.parse(iso);
                return localDate.format(OUTPUT_DATE_FMT);
            } catch (DateTimeParseException e) {
                return iso;
            }
        }

        return "-";
    }
}
