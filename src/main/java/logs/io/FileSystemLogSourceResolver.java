package logs.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;

public final class FileSystemLogSourceResolver implements LogSourceResolver {

    private static final Logger LOGGER = LogManager.getLogger(FileSystemLogSourceResolver.class);

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(".log", ".txt");

    public FileSystemLogSourceResolver() {
    }

    @Override
    public boolean supports(String pattern) {
        return pattern != null
            && !pattern.startsWith("http://")
            && !pattern.startsWith("https://");
    }

    @Override
    public List<LogSource> resolve(String pattern) throws IOException {
        if (pattern == null || pattern.isBlank()) {
            throw new IllegalArgumentException("Path pattern must not be null or blank");
        }

        Path path = toPath(pattern);

        Path fileNamePath = path.getFileName();
        String fileName = fileNamePath != null ? fileNamePath.toString() : "";
        boolean hasWildcard =
            fileName.contains("*") || fileName.contains("?") || fileName.contains("[");

        List<LogSource> result = new ArrayList<>();

        if (!hasWildcard) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("File not found: " + path);
            }
            if (!Files.isRegularFile(path)) {
                throw new IllegalArgumentException("Path is not a regular file: " + path);
            }
            if (!isSupportedExtension(path)) {
                throw new IllegalArgumentException(
                    "Unsupported file extension (only .log, .txt are supported): " + path
                );
            }

            LOGGER.info("Resolved single log file: {}", path);
            result.add(new LocalFileLogSource(path));
            return result;
        }

        Path dir = path.getParent() != null ? path.getParent() : Path.of(".");
        LOGGER.info("Resolving glob '{}' in directory '{}'", fileName, dir);

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, fileName)) {
            for (Path candidate : stream) {
                if (Files.isRegularFile(candidate) && isSupportedExtension(candidate)) {
                    LOGGER.info("Resolved log file by pattern: {}", candidate);
                    result.add(new LocalFileLogSource(candidate));
                }
            }
        } catch (IOException e) {
            LOGGER.error("I/O error while resolving pattern '{}'", pattern, e);
            throw e;
        }

        if (result.isEmpty()) {
            throw new IllegalArgumentException("No files matched pattern: " + pattern);
        }

        return result;
    }

    private Path toPath(String pattern) {
        try {
            return Path.of(pattern);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Invalid file path pattern: " + pattern, e);
        }
    }

    private boolean isSupportedExtension(Path path) {
        Path fileName = path.getFileName();
        if (fileName == null) {
            return false;
        }
        String name = fileName.toString().toLowerCase(Locale.ROOT);
        return SUPPORTED_EXTENSIONS.stream().anyMatch(name::endsWith);
    }
}
