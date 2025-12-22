package logs.output;

public class ConsoleOutputHandler implements OutputHandler {
    public ConsoleOutputHandler() {}

    @Override
    public void displayMessageString(String message) {
        System.out.println(message);
    }

    @Override
    public void close() {
        System.out.flush();
    }

    @Override
    public void exit(int exit) {
        System.exit(exit);
    }
}
