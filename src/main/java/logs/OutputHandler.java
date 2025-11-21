package logs;

public interface OutputHandler {
    void displayMessageString(String message);

    void close();

    void exit(int exit);
}
