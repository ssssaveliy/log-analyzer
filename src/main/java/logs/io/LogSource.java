package logs.io;

import java.io.BufferedReader;
import java.io.IOException;

public interface LogSource {

    String description();

    BufferedReader openReader() throws IOException;
}
