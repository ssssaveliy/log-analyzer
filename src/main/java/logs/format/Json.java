package logs.format;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import logs.model.Statistics;
import java.io.IOException;
import java.io.Writer;
import java.util.EnumSet;
import java.util.Objects;


public final class Json implements Format {

    private final ObjectMapper objectMapper;

    public Json() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String name() {
        return "json";
    }

    @Override
    public void write(Statistics statistics, Writer writer) throws IOException {
        write(statistics, writer, EnumSet.allOf(ReportSection.class));
    }

    @Override
    public void write(Statistics statistics,
                      Writer writer,
                      EnumSet<ReportSection> sections) throws IOException {
        Objects.requireNonNull(statistics, "statistics must not be null");
        Objects.requireNonNull(writer, "writer must not be null");
        Objects.requireNonNull(sections, "sections must not be null");

        objectMapper.writeValue(writer, statistics);
    }
}
