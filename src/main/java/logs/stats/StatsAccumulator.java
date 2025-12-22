package logs.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.TreeSet;

import logs.model.HttpStatus;
import logs.model.RequestPerDateStat;
import logs.model.ResourceStat;
import logs.model.ResponseCodeStat;
import logs.model.ResponseSizeStats;
import logs.model.Statistics;
import logs.parser.LogRecord;

public final class StatsAccumulator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final int TOP_RESOURCES_LIMIT = 10;
    private static final int DECIMAL_SCALE = 2;

    private final List<String> files = new ArrayList<>();

    private final List<Long> responseSizes = new ArrayList<>();
    private long totalRequests = 0L;
    private long bytesTotal = 0L;
    private long bytesMax = 0L;

    private final Map<String, Long> resourceCounts = new HashMap<>();
    private final Map<Integer, Long> statusCounts = new HashMap<>();
    private final Map<LocalDate, Long> dateCounts = new HashMap<>();
    private final Set<String> protocols = new TreeSet<>();

    private LocalDate filterFrom;
    private LocalDate filterTo;

    public StatsAccumulator() {}

    public void addFile(String description) {
        if (description != null && !description.isBlank()) {
            files.add(description);
        }
    }

    public void setFilterRange(LocalDate from, LocalDate to) {
        this.filterFrom = from;
        this.filterTo = to;
    }

    public void addRecord(LogRecord logRecord) {
        if (logRecord == null) {
            return;
        }

        totalRequests++;

        long size = logRecord.bodyBytesSent();
        responseSizes.add(size);
        bytesTotal += size;
        bytesMax = Math.max(bytesMax, size);

        String resource = logRecord.resource();
        if (resource != null && !resource.isBlank()) {
            resourceCounts.merge(resource, 1L, Long::sum);
        }

        int status = logRecord.status();
        statusCounts.merge(status, 1L, Long::sum);

        LocalDate date = logRecord.dateTime().toLocalDate();
        dateCounts.merge(date, 1L, Long::sum);

        String protocol = logRecord.protocol();
        if (protocol != null && !protocol.isBlank()) {
            protocols.add(protocol);
        }
    }

    public Statistics buildStatistics() {
        ResponseSizeStats responseSizeStats = calculateResponseSizeStatistics();
        List<ResourceStat> resources = calculateTopResourceStatistics();
        List<ResponseCodeStat> codes = calculateResponseCodeStatistics();
        List<RequestPerDateStat> perDate = calculateRequestsPerDateStatistics();
        List<String> protoc = new ArrayList<>(protocols);

        String filterFromIso = (filterFrom != null) ? filterFrom.toString() : null;
        String filterToIso = (filterTo != null) ? filterTo.toString() : null;

        List<String> filesCopy = new ArrayList<>(files);

        return new Statistics(
                filesCopy,
                totalRequests,
                responseSizeStats,
                resources,
                codes,
                perDate,
                protoc,
                filterFromIso,
                filterToIso,
                true
        );
    }

    private ResponseSizeStats calculateResponseSizeStatistics() {
        if (totalRequests <= 0) {
            return new ResponseSizeStats(0.0, 0.0, 0.0);
        }

        double averageSize = roundToTwoDecimalPlaces((double) bytesTotal / (double) totalRequests);
        double maxSize = (double) bytesMax;
        double percentile95 = calculateNinetyFifthPercentile(responseSizes);

        return new ResponseSizeStats(averageSize, maxSize, percentile95);
    }

    private List<ResourceStat> calculateTopResourceStatistics() {
        if (resourceCounts.isEmpty()) {
            return List.of();
        }

        return resourceCounts.entrySet().stream()
            .sorted(
                Comparator
                    .<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                    .reversed()
                    .thenComparing(Map.Entry::getKey)
            )
            .limit(TOP_RESOURCES_LIMIT)
            .map(entry -> new ResourceStat(entry.getKey(), entry.getValue()))
            .toList();
    }

    private List<ResponseCodeStat> calculateResponseCodeStatistics() {
        if (statusCounts.isEmpty()) {
            return List.of();
        }

        return statusCounts.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> new ResponseCodeStat(
                entry.getKey(),
                HttpStatus.reasonByCode(entry.getKey()),
                entry.getValue()
            ))
            .toList();
    }

    private List<RequestPerDateStat> calculateRequestsPerDateStatistics() {
        if (dateCounts.isEmpty() || totalRequests <= 0) {
            return List.of();
        }

        return dateCounts.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                LocalDate date = entry.getKey();
                long count = entry.getValue();

                double percentage = 100.0 * (double) count / (double) totalRequests;
                double roundedPercentage = roundToTwoDecimalPlaces(percentage);

                String dateStr = DATE_FMT.format(date);
                String weekday = date
                    .getDayOfWeek()
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

                return new RequestPerDateStat(
                    dateStr,
                    weekday,
                    count,
                    roundedPercentage
                );
            })
            .toList();
    }

    private static double calculateNinetyFifthPercentile(List<Long> values) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }
        List<Long> sorted = new ArrayList<>(values);
        sorted.sort(Long::compare);

        int n = sorted.size();
        int index = (int) Math.ceil(0.95 * n) - 1;
        if (index < 0) {
            index = 0;
        } else if (index >= n) {
            index = n - 1;
        }

        long percentileValue = sorted.get(index);
        return roundToTwoDecimalPlaces((double) percentileValue);
    }

    private static double roundToTwoDecimalPlaces(double value) {
        return new BigDecimal(Double.toString(value))
            .setScale(DECIMAL_SCALE, RoundingMode.HALF_UP)
            .doubleValue();
    }
}
