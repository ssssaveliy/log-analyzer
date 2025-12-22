package logs.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LocalFileLogSource implements LogSource {

    private static final Logger LOGGER = LogManager.getLogger(LocalFileLogSource.class);
    private final Path path;

    public LocalFileLogSource(Path path) {
        this.path = path;
    }

    @Override
    public String description() {
        return path.toString();
    }

    @Override
    public BufferedReader openReader() throws IOException {
        LOGGER.debug("Opening local log file: {}", path);
        return Files.newBufferedReader(path, StandardCharsets.UTF_8);
    }
}
