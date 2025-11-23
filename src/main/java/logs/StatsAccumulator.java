package logs;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public final class StatsAccumulator {

    private final List<String> files = new ArrayList<>();

    private long totalRequests = 0L;
    private long bytesTotal = 0L;
    private long bytesMax = 0L;
    private final List<Long> sizes = new ArrayList<>();

    private final Map<String, Long> resourceCounts = new HashMap<>();
    private final Map<Integer, Long> statusCounts = new HashMap<>();
    private final Map<LocalDate, Long> dateCounts = new HashMap<>();
    private final Set<String> protocols = new TreeSet<>();

    private LocalDate filterFrom;
    private LocalDate filterTo;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public void addFile(String description) {
        files.add(description);
    }

    public void setFilterRange(LocalDate from, LocalDate to) {
        this.filterFrom = from;
        this.filterTo = to;
    }

    public void addRecord(LogRecord logRecord) {
        totalRequests++;

        long size = logRecord.bodyBytesSent();
        bytesTotal += size;
        if (size > bytesMax) {
            bytesMax = size;
        }
        sizes.add(size);

        resourceCounts.merge(logRecord.resource(), 1L, Long::sum);
        statusCounts.merge(logRecord.status(), 1L, Long::sum);

        LocalDate d = logRecord.dateTime().toLocalDate();
        dateCounts.merge(d, 1L, Long::sum);

        if (logRecord.protocol() != null && !logRecord.protocol().isBlank()) {
            protocols.add(logRecord.protocol());
        }
    }

    public Statistics buildStatistics() {
        double avgBytes = 0.0;
        double maxBytes = 0.0;
        double p95Bytes = 0.0;

        if (totalRequests > 0) {
            maxBytes = (double) bytesMax;

            double rawAvg = (double) bytesTotal / (double) totalRequests;
            avgBytes = round2(rawAvg);

            List<Long> sorted = new ArrayList<>(sizes);
            sorted.sort(Long::compareTo);
            int size = sorted.size();
            if (size > 0) {
                double p = 0.95;
                double r = 1.0 + (size - 1) * p;
                int k = (int) Math.floor(r);
                double d = r - k;

                double v_k = sorted.get(k - 1);
                double v_k1 = sorted.get(Math.min(k, size - 1));

                double rawP95 = v_k + d * (v_k1 - v_k);
                p95Bytes = round2(rawP95);
            }
        }

        ResponseSizeStats responseSizeStats = new ResponseSizeStats(avgBytes, maxBytes, p95Bytes);

        List<ResourceStat> resources = resourceCounts.entrySet().stream()
                .sorted((longEntry, longEntry1) -> {
                    int compare = Long.compare(longEntry1.getValue(), longEntry.getValue());
                    if (compare != 0) return compare;
                    return longEntry.getKey().compareTo(longEntry1.getKey());
                })
                .limit(10)
                .map(element -> new ResourceStat(element.getKey(), element.getValue()))
                .toList();

        List<ResponseCodeStat> codes = statusCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(element ->
                        new ResponseCodeStat(element.getKey(), httpStatusName(element.getKey()), element.getValue()))
                .toList();

        List<RequestPerDateStat> perDate = new ArrayList<>();
        if (totalRequests > 0) {
            List<LocalDate> dates = new ArrayList<>(dateCounts.keySet());
            Collections.sort(dates);
            for (LocalDate date : dates) {
                long count = dateCounts.getOrDefault(date, 0L);
                double percent = 100.0 * ((double) count / (double) totalRequests);
                percent = round2(percent);

                String weekday =
                        date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH); // "Friday", "Sunday"

                perDate.add(new RequestPerDateStat(date.format(DATE_FMT), weekday, count, percent));
            }
        }

        List<String> filesCopy = new ArrayList<>(files);
        List<String> protoc = new ArrayList<>(protocols);

        String filterFromIso = (filterFrom != null) ? filterFrom.toString() : null;
        String filterToIso = (filterTo != null) ? filterTo.toString() : null;

        return new Statistics(
                filesCopy,
                totalRequests,
                responseSizeStats,
                resources,
                codes,
                perDate,
                protoc,
                filterFromIso,
                filterToIso);
    }

    private static double round2(double value) {
        return new BigDecimal(Double.toString(value))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String httpStatusName(int code) {
        return switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 202 -> "Accepted";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "Unknown";
        };
    }
}
