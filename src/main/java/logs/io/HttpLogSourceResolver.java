package logs.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Objects;

public final class HttpLogSourceResolver implements LogSourceResolver {

    private static final Logger LOGGER = LogManager.getLogger(HttpLogSourceResolver.class);

    public HttpLogSourceResolver() {}

    @Override
    public boolean supports(String pattern) {
        return pattern != null
            && (pattern.startsWith("http://") || pattern.startsWith("https://"));
    }

    @Override
    public List<LogSource> resolve(String pattern) throws IOException {
        Objects.requireNonNull(pattern, "pattern must not be null");

        try {
            LOGGER.info("Treat '{}' as HTTP(S) log source", pattern);
            URI uri = URI.create(pattern);
            return List.of(new UrlLogSource(uri));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Invalid HTTP(S) URL: {}", pattern);
            throw new IOException("Invalid HTTP(S) URL: " + pattern, e);
        }
    }
}
