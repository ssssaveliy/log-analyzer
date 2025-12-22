package logs.parser;

import java.time.LocalDateTime;

public record LogRecord(
        LocalDateTime dateTime,
        String remoteAdr,
        String method,
        String resource,
        String protocol,
        int status,
        long bodyBytesSent) {}
