package logs;

import java.io.IOException;
import java.io.Writer;
import java.util.Locale;

public class Adoc implements Format {

    @Override
    public String name() {
        return "adoc";
    }

    @Override
    public void write(Statistics statistics, Writer writer) throws IOException {
        writer.write("= Отчёт по логам NGINX\n\n");

        writer.write("== Общая статистика\n\n");
        writer.write("|===\n");
        writer.write("|Метрика |Значение\n");

        writer.write(String.format(Locale.ROOT, "|Файл(-ы) |`%s`\n", String.join("`, `", statistics.files())));
        writer.write(String.format(Locale.ROOT, "|Количество запросов |%,d\n", statistics.totalRequestsCount()));

        ResponseSizeStats rs = statistics.responseSizeInBytes();
        writer.write(String.format(Locale.ROOT, "|Средний размер ответа |%fb\n", rs.averageBytes()));
        writer.write(String.format(Locale.ROOT, "|Макс. размер ответа |%fb\n", rs.maxBytes()));
        writer.write(String.format(Locale.ROOT, "|95p размера ответа |%fb\n", rs.p95Bytes()));
        writer.write("|===\n\n");

        writer.write("== Запрашиваемые ресурсы (топ-10)\n\n");
        writer.write("|===\n");
        writer.write("|Ресурс |Количество\n");
        for (ResourceStat r : statistics.resources()) {
            writer.write(String.format(Locale.ROOT, "|`%s` |%,d\n", r.resource(), r.totalRequestsCount()));
        }
        writer.write("|===\n\n");

        writer.write("== Коды ответа\n\n");
        writer.write("|===\n");
        writer.write("|Код |Имя |Количество\n");
        for (ResponseCodeStat r : statistics.responseCodes()) {
            writer.write(String.format(Locale.ROOT, "|%d |%s |%,d\n", r.code(), r.name(), r.totalResponsesCount()));
        }
        writer.write("|===\n\n");

        if (!statistics.requestsPerDate().isEmpty()) {
            writer.write("== Распределение запросов по датам\n\n");
            writer.write("|===\n");
            writer.write("|Дата |День недели |Кол-во |Доля, %\n");
            for (RequestPerDateStat r : statistics.requestsPerDate()) {
                writer.write(String.format(
                        Locale.ROOT,
                        "|%s |%s |%,d |%.2f\n",
                        r.date(),
                        r.weekday(),
                        r.totalRequestsCount(),
                        r.totalRequestsPercentage()));
            }
            writer.write("|===\n\n");
        }

        if (!statistics.uniqueProtocols().isEmpty()) {
            writer.write("== Используемые протоколы\n\n");
            writer.write("`" + String.join("`, `", statistics.uniqueProtocols()) + "`\n");
        }
    }
}
