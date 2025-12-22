package logs.parser;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogParser {

    private static final Logger LOGGER = LogManager.getLogger(LogParser.class);
    private static final Pattern LINE_PATTERN =
            Pattern.compile("^(\\S+) \\S+ \\S+ \\[([^]]+)] \"([^\"]*)\" (\\d{3}) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$");

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    private LogParser() {}

    public static LogRecord parse(String line) {
        Matcher matcher = LINE_PATTERN.matcher(line);
        if (!matcher.matches()) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.warn("Line does not match nginx log pattern and will be skipped: {}", line);
            }
            return null;
        }

        String remoteAdr = matcher.group(1);
        String timeLocal = matcher.group(2);
        String request = matcher.group(3);
        String statusStr = matcher.group(4);
        String bytesStr = matcher.group(5);

        LocalDateTime dateTime;
        try {
            ZonedDateTime zdt = ZonedDateTime.parse(timeLocal, TIME_FORMATTER);
            dateTime = zdt.toLocalDateTime();
        } catch (Exception e) {
            return null;
        }

        String method = "";
        String resource = "";
        String protocol = "";

        if (!request.isBlank()) {
            String[] parts = request.split(" ");
            if (parts.length >= 2) {
                method = parts[0];
                resource = parts[1];
                if (parts.length >= 3) {
                    protocol = parts[2];
                }
            } else {
                return null;
            }
        }

        int status;
        long bytes;
        try {
            status = Integer.parseInt(statusStr);
            bytes = Long.parseLong(bytesStr);
        } catch (NumberFormatException ex) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Failed to parse status/bytes in line: {}", line, ex);
            }
            return null;
        }

        return new LogRecord(dateTime, remoteAdr, method, resource, protocol, status, bytes);
    }
}
