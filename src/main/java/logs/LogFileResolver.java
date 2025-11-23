package logs;

import java.io.IOException;
import java.net.URI;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogFileResolver {
    private static final Logger LOGGER = LogManager.getLogger(LogFileResolver.class);

    public List<LogSource> resolve(String pathPattern) throws IOException {
        if (pathPattern == null || pathPattern.isBlank()) {
            throw new IllegalArgumentException("Path pattern must not be null or blank");
        }
        LOGGER.info("Resolving path pattern: {}", pathPattern);
        List<LogSource> result = new ArrayList<>();

        if (pathPattern.startsWith("http://") || pathPattern.startsWith("https://")) {
            LOGGER.info("Treat '{}' as HTTP(S) log source", pathPattern);
            result.add(new UrlLogSource(URI.create(pathPattern)));
            return result;
        }

        Path path = Path.of(pathPattern);

        Path fileNamePath = path.getFileName();
        String fileName = fileNamePath != null ? fileNamePath.toString() : "";
        boolean hasWildcard = fileName.contains("*") || fileName.contains("?") || fileName.contains("[");

        if (!hasWildcard) {
            LOGGER.debug("Resolving single local file: {}", path);
            if (!Files.exists(path)) {
                LOGGER.warn("Input file does not exist: {}", path);
                throw new IllegalArgumentException("Input file not found: " + path);
            }
            if (!Files.isRegularFile(path)) {
                LOGGER.warn("Input path is not a regular file: {}", path);
                throw new IllegalArgumentException("Input path is not a regular file: " + path);
            }
            if (!isSupportedExtension(path)) {
                LOGGER.warn("Unsupported file extension: {}", path);
                throw new IllegalArgumentException("Unsupported file extension: " + path);
            }
            result.add(new LocalFileLogSource(path));
            return result;
        }

        Path dir = path.getParent();
        if (dir == null) {
            dir = Path.of(".");
        }

        LOGGER.info("Resolving glob in directory '{}' with pattern '{}'", dir, fileName);
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, fileName)) {
            for (Path p : stream) {
                LOGGER.debug("Matched log file: {}", p);
                if (Files.isRegularFile(p) && isSupportedExtension(p)) {
                    result.add(new LocalFileLogSource(p));
                }
            }
        }

        if (result.isEmpty()) {
            LOGGER.warn("Glob pattern '{}' did not match any supported files", pathPattern);
            throw new IllegalArgumentException("No files matched pattern: " + pathPattern);
        }

        return result;
    }

    private boolean isSupportedExtension(Path path) {
        if (path == null) {
            return false;
        }
        Path fileName = path.getFileName();
        if (fileName == null) {
            return false;
        }

        String name = fileName.toString().toLowerCase();
        return name.endsWith(".log") || name.endsWith(".txt");
    }
}
