package logs;

import java.io.IOException;
import java.io.Writer;

public interface Format {
    String name();

    void write(Statistics statistics, Writer writer) throws IOException;
}
