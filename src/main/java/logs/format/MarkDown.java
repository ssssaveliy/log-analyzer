package logs.format;

import logs.model.RequestPerDateStat;
import logs.model.ResourceStat;
import logs.model.ResponseCodeStat;
import logs.model.ResponseSizeStats;
import logs.model.Statistics;
import java.io.IOException;
import java.io.Writer;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class MarkDown implements Format {

    public MarkDown() {}

    @Override
    public String name() {
        return "markdown";
    }

    @Override
    public void write(Statistics statistics, Writer writer) throws IOException {
        write(statistics, writer, EnumSet.allOf(ReportSection.class));
    }

    @Override
    public void write(Statistics statistics,
                      Writer writer,
                      EnumSet<ReportSection> sections) throws IOException {
        Objects.requireNonNull(statistics, "statistics must not be null");
        Objects.requireNonNull(writer, "writer must not be null");
        Objects.requireNonNull(sections, "sections must not be null");

        if (sections.contains(ReportSection.SUMMARY)) {
            writeSummary(statistics, writer);
        }
        if (sections.contains(ReportSection.RESOURCES)) {
            writeResources(statistics, writer);
        }
        if (sections.contains(ReportSection.RESPONSE_CODES)) {
            writeResponseCodes(statistics, writer);
        }
        if (sections.contains(ReportSection.REQUESTS_PER_DATE)) {
            writeRequestsPerDate(statistics, writer);
        }
    }

    private void writeSummary(Statistics statistics, Writer writer) throws IOException {
        writer.write("#### Общая информация\n\n");

        List<String> files = statistics.files();
        String filesJoined = "`" + String.join("`, `", files) + "`";

        writer.write("|        Метрика        |          Значение |\n");
        writer.write("|:---------------------:|------------------:|\n");
        writer.write(String.format(Locale.ROOT, "|       Файл(-ы)        | %s |\n", filesJoined));
        writer.write(String.format(Locale.ROOT, "|  Количество запросов  | %,d |\n", statistics.totalRequestsCount()));

        ResponseSizeStats rs = statistics.responseSizeInBytes();
        writer.write(String.format(Locale.ROOT, "| Средний размер ответа | %.0fb |\n", rs.averageBytes()));
        writer.write(String.format(Locale.ROOT, "|  Макс. размер ответа  | %.0fb |\n", rs.maxBytes()));
        writer.write(String.format(Locale.ROOT, "|  95p размера ответа   | %.0fb |\n\n", rs.p95Bytes()));
    }

    private void writeResources(Statistics statistics, Writer writer) throws IOException {
        writer.write("#### Запрашиваемые ресурсы (топ-10)\n\n");
        writer.write("|     Ресурс      | Количество |\n");
        writer.write("|:---------------:|-----------:|\n");

        for (ResourceStat r : statistics.resources()) {
            writer.write(String.format(
                Locale.ROOT,
                "| `%s` | %,d |\n",
                r.resource(),
                r.totalRequestsCount()
            ));
        }
        writer.write("\n");
    }

    private void writeResponseCodes(Statistics statistics, Writer writer) throws IOException {
        writer.write("#### Коды ответа\n\n");
        writer.write("| Код |          Имя          | Количество |\n");
        writer.write("|:---:|:---------------------:|-----------:|\n");

        for (ResponseCodeStat r : statistics.responseCodes()) {
            writer.write(String.format(
                Locale.ROOT,
                "| %d | %s | %,d |\n",
                r.code(),
                r.name(),
                r.totalResponsesCount()
            ));
        }
        writer.write("\n");
    }

    private void writeRequestsPerDate(Statistics statistics, Writer writer) throws IOException {
        if (statistics.requestsPerDate().isEmpty()) {
            return;
        }

        writer.write("#### Запросы по датам\n\n");
        writer.write("|    Дата    | День недели | Количество | Доля, % |\n");
        writer.write("|:----------:|:-----------:|-----------:|--------:|\n");

        for (RequestPerDateStat r : statistics.requestsPerDate()) {
            String date = r.date();
            writer.write(String.format(
                Locale.ROOT,
                "| %s | %s | %,d | %.2f |\n",
                date,
                r.weekday(),
                r.totalRequestsCount(),
                r.totalRequestsPercentage()
            ));
        }
        writer.write("\n");
    }
}
