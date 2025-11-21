package logs;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        LOGGER.info("here statr main metod");
        OutputHandler out = new ConsoleOutputHandler();
        Parsed argParser = ArgParser.parse(args);
        out.displayMessageString(String.valueOf(argParser));
        LogsApp logsApp = new LogsApp(out, List.of(new Json(), new MarkDown(), new Adoc()));
        int countExit = logsApp.run(args);
        out.close();
        out.exit(countExit);
    }
}
