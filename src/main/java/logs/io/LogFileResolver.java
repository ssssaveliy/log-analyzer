package logs.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public final class LogFileResolver {

    private static final Logger LOGGER = LogManager.getLogger(LogFileResolver.class);

    private final List<LogSourceResolver> delegates;

    public LogFileResolver() {
        this.delegates = List.of(
            new HttpLogSourceResolver(),
            new FileSystemLogSourceResolver()
        );
    }

    public List<LogSource> resolve(String pathPattern) throws IOException {
        Objects.requireNonNull(pathPattern, "pathPattern must not be null");

        if (pathPattern.isBlank()) {
            throw new IllegalArgumentException("Path pattern must not be blank");
        }
        LOGGER.info("Resolving path pattern: {}", pathPattern);

        for (LogSourceResolver resolver : delegates) {
            if (resolver.supports(pathPattern)) {
                return resolver.resolve(pathPattern);
            }
        }

        throw new IllegalArgumentException("Unsupported log source pattern: " + pathPattern);
    }
}
