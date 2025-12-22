package logs.format;

import logs.model.RequestPerDateStat;
import logs.model.ResourceStat;
import logs.model.ResponseCodeStat;
import logs.model.ResponseSizeStats;
import logs.model.Statistics;

import java.io.IOException;
import java.io.Writer;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;

public final class Adoc implements Format {

    private Writer writer;

    public Adoc() {
    }

    @Override
    public String name() {
        return "adoc";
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

        this.writer = writer;
        try {
            writeHeader();

            if (sections.contains(ReportSection.SUMMARY)) {
                writeSummary(statistics);
            }
            if (sections.contains(ReportSection.RESOURCES)) {
                writeResources(statistics);
            }
            if (sections.contains(ReportSection.RESPONSE_CODES)) {
                writeResponseCodes(statistics);
            }
            if (sections.contains(ReportSection.REQUESTS_PER_DATE)) {
                writeRequestsPerDate(statistics);
            }

            writeProtocols(statistics);
        } finally {
            this.writer = null;
        }
    }

    private void writeln(String text) throws IOException {
        writer.write(text);
        writer.write(System.lineSeparator());
    }

    private void writeHeader() throws IOException {
        writeln("= Отчёт по логам NGINX");
        writeln("");
    }

    private void writeSummary(Statistics statistics) throws IOException {
        writeln("== Общая статистика");
        writeln("");

        writeln("|===");
        writeln("|Метрика |Значение");

        writer.write(String.format(
            Locale.ROOT,
            "|Файл(-ы) |`%s`%n",
            String.join("`, `", statistics.files())
        ));
        writer.write(String.format(
            Locale.ROOT,
            "|Количество запросов |%,d%n",
            statistics.totalRequestsCount()
        ));

        ResponseSizeStats rs = statistics.responseSizeInBytes();
        writer.write(String.format(Locale.ROOT, "|Средний размер ответа |%fb%n", rs.averageBytes()));
        writer.write(String.format(Locale.ROOT, "|Макс. размер ответа |%fb%n", rs.maxBytes()));
        writer.write(String.format(Locale.ROOT, "|95p размера ответа |%fb%n", rs.p95Bytes()));

        writeln("|===");
        writeln("");
    }

    private void writeResources(Statistics statistics) throws IOException {
        writeln("== Запрашиваемые ресурсы (топ-10)");
        writeln("");

        writeln("|===");
        writeln("|Ресурс |Количество");

        for (ResourceStat r : statistics.resources()) {
            writer.write(String.format(
                Locale.ROOT,
                "|`%s` |%,d%n",
                r.resource(),
                r.totalRequestsCount()
            ));
        }

        writeln("|===");
        writeln("");
    }

    private void writeResponseCodes(Statistics statistics) throws IOException {
        writeln("== Коды ответа");
        writeln("");

        writeln("|===");
        writeln("|Код |Имя |Количество");

        for (ResponseCodeStat r : statistics.responseCodes()) {
            writer.write(String.format(
                Locale.ROOT,
                "|%d |%s |%,d%n",
                r.code(),
                r.name(),
                r.totalResponsesCount()
            ));
        }

        writeln("|===");
        writeln("");
    }

    private void writeRequestsPerDate(Statistics statistics) throws IOException {
        writeln("== Распределение запросов по датам");
        writeln("");

        if (!statistics.requestsPerDate().isEmpty()) {
            writeln("|===");
            writeln("|Дата |День недели |Кол-во |Доля, %");

            for (RequestPerDateStat r : statistics.requestsPerDate()) {
                writer.write(String.format(
                    Locale.ROOT,
                    "|%s |%s |%,d |%.2f%n",
                    r.date(),
                    r.weekday(),
                    r.totalRequestsCount(),
                    r.totalRequestsPercentage()
                ));
            }

            writeln("|===");
            writeln("");
        } else {
            if (statistics.datesCollected()) {
                writeln("Нет запросов, попадающих под выбранный фильтр по датам.");
            } else {
                writeln("Статистика по датам не собиралась.");
            }
            writeln("");
        }
    }

    private void writeProtocols(Statistics statistics) throws IOException {
        if (statistics.uniqueProtocols().isEmpty()) {
            return;
        }

        writeln("== Используемые протоколы");
        writeln("");
        writeln("`" + String.join("`, `", statistics.uniqueProtocols()) + "`");
    }
}
