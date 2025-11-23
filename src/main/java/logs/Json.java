package logs;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Json implements Format {

    @Override
    public String name() {
        return "json";
    }

    @Override
    public void write(Statistics statistics, Writer writer) throws IOException {
        writer.write("{\n");

        writer.write("  \"files\": [\n");
        List<String> fileNames = new ArrayList<>();
        for (String string : statistics.files()) {
            String base = string;
            try {
                Path path = Path.of(string);
                Path fileName = path.getFileName();
                if (fileName != null) {
                    base = fileName.toString();
                }
            } catch (Exception ignored) {
            }
            fileNames.add(base);
        }
        for (int i = 0; i < fileNames.size(); i++) {
            writer.write("    " + quote(fileNames.get(i)));
            if (i + 1 < fileNames.size()) {
                writer.write(",");
            }
            writer.write("\n");
        }
        writer.write("  ],\n");

        writer.write("  \"totalRequestsCount\": " + statistics.totalRequestsCount() + ",\n");

        ResponseSizeStats responseSizeStats = statistics.responseSizeInBytes();
        writer.write("  \"responseSizeInBytes\": {\n");
        writer.write("    \"average\": " + responseSizeStats.averageBytes() + ",\n");
        writer.write("    \"max\": " + responseSizeStats.maxBytes() + ",\n");
        writer.write("    \"p95\": " + responseSizeStats.p95Bytes() + "\n");
        writer.write("  },\n");

        writer.write("  \"resources\": [\n");
        for (int i = 0; i < statistics.resources().size(); i++) {
            ResourceStat resourceStat = statistics.resources().get(i);
            writer.write("    {\n");
            writer.write("      \"resource\": " + quote(resourceStat.resource()) + ",\n");
            writer.write("      \"totalRequestsCount\": " + resourceStat.totalRequestsCount() + "\n");
            writer.write("    }");
            if (i + 1 < statistics.resources().size()) {
                writer.write(",");
            }
            writer.write("\n");
        }
        writer.write("  ],\n");

        writer.write("  \"responseCodes\": [\n");
        for (int i = 0; i < statistics.responseCodes().size(); i++) {
            ResponseCodeStat responseCodeStat = statistics.responseCodes().get(i);
            writer.write("    {\n");
            writer.write("      \"code\": " + responseCodeStat.code() + ",\n");
            writer.write("      \"totalResponsesCount\": " + responseCodeStat.totalResponsesCount() + "\n");
            writer.write("    }");
            if (i + 1 < statistics.responseCodes().size()) {
                writer.write(",");
            }
            writer.write("\n");
        }
        writer.write("  ],\n");

        writer.write("  \"requestsPerDate\": [\n");
        for (int i = 0; i < statistics.requestsPerDate().size(); i++) {
            RequestPerDateStat requestPerDateStat = statistics.requestsPerDate().get(i);
            writer.write("    {\n");
            writer.write("      \"date\": " + quote(requestPerDateStat.date()) + ",\n");
            writer.write("      \"weekday\": " + quote(requestPerDateStat.weekday()) + ",\n");
            writer.write("      \"totalRequestsCount\": " + requestPerDateStat.totalRequestsCount() + ",\n");
            writer.write("      \"totalRequestsPercentage\": "
                    + String.format(Locale.US, "%.2f", requestPerDateStat.totalRequestsPercentage()) + "\n");
            writer.write("    }");
            if (i + 1 < statistics.requestsPerDate().size()) {
                writer.write(",");
            }
            writer.write("\n");
        }
        writer.write("  ],\n");

        writer.write("  \"uniqueProtocols\": [\n");
        for (int i = 0; i < statistics.uniqueProtocols().size(); i++) {
            writer.write("    " + quote(statistics.uniqueProtocols().get(i)));
            if (i + 1 < statistics.uniqueProtocols().size()) {
                writer.write(",");
            }
            writer.write("\n");
        }
        writer.write("  ]\n");

        writer.write("}\n");
    }

    private String quote(String string) {
        StringBuilder sb = new StringBuilder();
        sb.append('"');
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
