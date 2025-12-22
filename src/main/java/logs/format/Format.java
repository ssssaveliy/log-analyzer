package logs.format;

import logs.model.Statistics;

import java.io.IOException;
import java.io.Writer;
import java.util.EnumSet;

public interface Format {
    String name();

    void write(Statistics statistics, Writer writer) throws IOException;

    default void write(Statistics statistics, Writer writer, EnumSet<ReportSection> sections) throws IOException {
        write(statistics, writer);
    }
}
