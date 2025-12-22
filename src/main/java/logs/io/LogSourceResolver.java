package logs.io;

import java.io.IOException;
import java.util.List;

public interface LogSourceResolver {
    boolean supports(String pattern);

    List<LogSource> resolve(String pattern) throws IOException;
}
