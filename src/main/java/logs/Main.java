package logs;

import logs.cli.LogsApp;
import logs.output.ConsoleOutputHandler;
import logs.output.OutputHandler;
import logs.parser.ArgParser;
import logs.parser.Parsed;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        LOGGER.info("here statr main metod");
        OutputHandler out = new ConsoleOutputHandler();
        Parsed argParser = ArgParser.parse(args);
        out.displayMessageString(String.valueOf(argParser));
        LogsApp logsApp = new LogsApp(out);
        int countExit = logsApp.run(args);
        out.close();
        out.exit(countExit);
    }
}
