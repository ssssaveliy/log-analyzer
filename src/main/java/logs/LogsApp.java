package logs;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogsApp {
    private static final Logger LOGGER = LogManager.getLogger(LogsApp.class);
    private final OutputHandler out;
    private final Map<String, Format> formatMap;
    private static final Set<String> allowedKeys = Set.of("path", "format", "output", "from", "to");

    public LogsApp(OutputHandler out, List<Format> formats) {
        this.out = out;
        this.formatMap = formats.stream().collect(Collectors.toMap(f -> f.name().toLowerCase(Locale.ROOT), f -> f));
    }

    public int run(String[] args) {
        try {
            if (args == null) {
                out.displayMessageString("No arguments");
                return 2;
            }

            LOGGER.info("LogsApp started with args: {}", (Object) args);
            Parsed parsed = ArgParser.parse(args);
            LOGGER.debug("Parsed options: {}", parsed.options());
            Map<String, List<String>> opts = parsed.options();

            if (opts == null || opts.isEmpty()) {
                out.displayMessageString("No arguments provided\n");
                return 2;
            }

            for (String key : opts.keySet()) {
                if (!allowedKeys.contains(key)) {
                    throw new IllegalArgumentException("Unsupported parameter: --" + key);
                }
            }

            List<String> pathPatterns = ArgParser.reqListOfPath(opts, "path");
            if (pathPatterns == null || pathPatterns.isEmpty()) {
                out.displayMessageString("At least one --path must be provided" + System.lineSeparator());
                return 2;
            }
            LOGGER.info("Path patterns: {}", pathPatterns);

            String formatName = ArgParser.requiredPath(opts, "format").toLowerCase(Locale.ROOT);

            Format format = formatMap.get(formatName);
            LOGGER.info("Selected output format: {}", formatName);

            if (format == null) {
                out.displayMessageString("Unsupported format: " + formatName + "\n");
                return 2;
            }

            String outputPath = ArgParser.requiredPath(opts, "output");
            if (outputPath == null) {
                throw new IllegalArgumentException("Missing required parameter: --output");
            }
            Path outPath = Path.of(outputPath);

            if (Files.exists(outPath)) {
                out.displayMessageString("Output file already exists: " + outPath + "\n");
                return 2;
            }
            Path parent = outPath.getParent();
            if (parent != null) {
                if (!Files.exists(parent) || !Files.isDirectory(parent)) {
                    out.displayMessageString("Output directory does not exist: " + parent + "\n");
                    return 2;
                }
                if (!Files.isWritable(parent)) {
                    out.displayMessageString("Output directory is not writable: " + parent + "\n");
                    return 2;
                }
            }

            Path outFileName = outPath.getFileName();
            String outNameLower = (outFileName != null ? outFileName.toString() : "")
                .toLowerCase(Locale.ROOT);
            if ((formatName.equals("json") && !outNameLower.endsWith(".json"))
                    || (formatName.equals("markdown") && !outNameLower.endsWith(".md"))
                    || (formatName.equals("adoc") && !outNameLower.endsWith(".ad"))) {
                out.displayMessageString("Output file extension does not match chosen format\n");
                return 2;
            }

            String fromRaw = ArgParser.optionalPath(opts, "from").orElse(null);
            String toRaw = ArgParser.optionalPath(opts, "to").orElse(null);

            LocalDate fromDate = null;
            LocalDate toDate = null;

            try {
                if (fromRaw != null) {
                    fromDate = LocalDate.parse(fromRaw);
                }
                if (toRaw != null) {
                    toDate = LocalDate.parse(toRaw);
                }
            } catch (DateTimeParseException e) {
                out.displayMessageString("Date must be in ISO8601 format: yyyy-MM-dd\n");
                return 2;
            }

            if (fromDate != null && toDate != null && !fromDate.isBefore(toDate)) {
                out.displayMessageString("Invalid date range: from must be < to\n");
                return 2;
            }

            LogFileResolver resolver = new LogFileResolver();
            List<LogSource> sources = new ArrayList<>();

            for (String pattern : pathPatterns) {
                sources.addAll(resolver.resolve(pattern));
            }

            if (sources.isEmpty()) {
                out.displayMessageString("No input files found\n");
                return 2;
            }

            StatsAccumulator accumulator = new StatsAccumulator();

            accumulator.setFilterRange(fromDate, toDate);
            LOGGER.info("Date filter: from={} to={}", fromDate, toDate);

            LOGGER.info("Total log sources to process: {}", sources.size());
            for (LogSource src : sources) {
                accumulator.addFile(src.description());

                LOGGER.info("Reading log source: {}", src.description());
                try (BufferedReader reader = src.openReader()) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        LogRecord logRecord = LogParser.parse(line);
                        if (logRecord == null) {
                            if (LOGGER.isDebugEnabled()) {
                                LOGGER.debug("Skipped unparsable line from {}.", src.description());
                            }
                            continue;
                        }

                        LocalDate d = logRecord.dateTime().toLocalDate();

                        if (fromDate != null && d.isBefore(fromDate)) {
                            continue;
                        }
                        if (toDate != null && d.isAfter(toDate)) {
                            continue;
                        }

                        accumulator.addRecord(logRecord);
                    }
                }
            }

            Statistics statistics = accumulator.buildStatistics();
            LOGGER.info(
                    "Statistics built: totalRequests={}, filesCount={}",
                    statistics.totalRequestsCount(),
                    statistics.files().size());

            try (Writer writer = Files.newBufferedWriter(outPath)) {
                format.write(statistics, writer);
            }

            return 0;
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Usage error: {}", e.getMessage());
            out.displayMessageString(e.getMessage() + System.lineSeparator());
            return 2;
        } catch (IOException e) {
            LOGGER.error("I/O error during application run", e);
            out.displayMessageString("I/O error: " + e.getMessage() + System.lineSeparator());
            return 1;
        } catch (Exception e) {
            LOGGER.error("Unexpected error during application run", e);
            out.displayMessageString("Unexpected error: " + e.getMessage() + System.lineSeparator());
            return 1;
        }
    }
}
