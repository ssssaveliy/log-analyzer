package logs.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import logs.model.HttpStatus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class UrlLogSource implements LogSource {

    private static final Logger LOGGER = LogManager.getLogger(UrlLogSource.class);
    private final URI uri;

    public UrlLogSource(URI uri) {
        this.uri = uri;
    }

    @Override
    public String description() {
        return uri.toString();
    }

    @Override
    public BufferedReader openReader() throws IOException {
        LOGGER.info("Downloading logs from URL: {}", uri);
        try {
            HttpResponse<InputStream> response;
            try (HttpClient client = HttpClient.newHttpClient()) {
                HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
                response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            }

            int code = response.statusCode();
            LOGGER.info("Received HTTP {} from {}", code, uri);
            if (code == HttpStatus.NOT_FOUND.code()) {
                LOGGER.warn("Remote file not found (404): {}", uri);
                throw new IOException("Remote file not found: " + uri);
            }
            if (code >= HttpStatus.BAD_REQUEST.code()) {
                String reason = HttpStatus.reasonByCode(code);
                LOGGER.warn("Remote server returned {} {} for {}", code, reason, uri);
                throw new IOException("Remote server returned " + code + " " + reason + " for: " + uri);
            }

            return new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Interrupted while downloading {}", uri, e);
            throw new IOException("Interrupted while downloading " + uri, e);
        }
    }
}
