package logs.format;

import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public final class ReportFormats {

    private static final Map<String, Supplier<Format>> FACTORIES = Map.of(
            "adoc", Adoc::new,
            "json", Json::new,
            "markdown", MarkDown::new);

    private ReportFormats() {}

    public static Format create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Format must not be null or blank");
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        Supplier<Format> factory = FACTORIES.get(normalized);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown format: " + name);
        }
        return factory.get();
    }
}
