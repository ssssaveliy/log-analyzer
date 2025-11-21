package logs;

import java.util.*;

public final class ArgParser {

    private ArgParser() {}

    private static final Map<String, String> SHORT_MAP = Map.of(
            "p", "path",
            "f", "format",
            "o", "output");

    public static Parsed parse(String[] argv) {
        Map<String, List<String>> opts = new LinkedHashMap<>();
        String lastOption = null;

        for (int i = 0; i < argv.length; i++) {
            String string = argv[i];

            if (string.startsWith("--")) {
                String body = string.substring(2);
                int index = body.indexOf('=');

                String key;
                String val;
                if (index >= 0) {
                    key = body.substring(0, index).toLowerCase(Locale.ROOT);
                    val = body.substring(index + 1);
                    if (key.isEmpty()) {
                        throw new IllegalArgumentException("Invalid option: " + string);
                    }
                } else {
                    key = body.toLowerCase(Locale.ROOT);
                    val = extractValue(argv, i, key);
                    i++;
                }

                putOption(opts, key, val);
                lastOption = key;
                continue;
            }

            if (string.startsWith("-") && string.length() > 1) {
                String body = string.substring(1);

                String flag = body.substring(0, 1);
                String key = SHORT_MAP.get(flag);

                if (key == null) {
                    throw new IllegalArgumentException("Unknown option -" + flag);
                }

                String value;
                if (body.length() > 1) {
                    if (body.charAt(1) == '=') {
                        value = body.substring(2);
                    } else {
                        value = body.substring(1);
                    }
                    if (value.isEmpty()) {
                        value = extractValue(argv, i, flag);
                        i++;
                    }
                } else {
                    value = extractValue(argv, i, flag);
                    i++;
                }

                putOption(opts, key, value);
                lastOption = key;
                continue;
            }

            if ("path".equals(lastOption)) {
                putOption(opts, "path", string);
                continue;
            }

            throw new IllegalArgumentException("Unexpected argument: " + string);
        }

        return new Parsed(opts);
    }

    public static String requiredPath(Map<String, List<String>> map, String key) {
        List<String> values = map.get(key);
        if (values == null
                || values.isEmpty()
                || values.getFirst() == null
                || values.getFirst().isBlank()) {
            throw new IllegalArgumentException("Missing --" + key);
        }
        return values.getFirst();
    }

    public static Optional<String> optionalPath(Map<String, List<String>> map, String key) {
        List<String> values = map.get(key);
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        String valuesFirst = values.getFirst();
        if (valuesFirst == null || valuesFirst.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(valuesFirst);
    }

    public static List<String> reqListOfPath(Map<String, List<String>> map, String key) {
        List<String> values = map.get(key);
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Missing --" + key);
        }
        return List.copyOf(values);
    }

    private static boolean isSignedIntToken(String string) {
        return string != null && string.matches("-?\\d+");
    }

    private static boolean canConsumeValue(String[] argv, int i) {
        if (i + 1 >= argv.length) {
            return false;
        }
        String next = argv[i + 1];
        if (next.startsWith("--")) {
            return false;
        }
        return !next.startsWith("-") || isSignedIntToken(next);
    }

    private static String extractValue(String[] argv, int i, String keyForError) {
        if (!canConsumeValue(argv, i)) {
            throw new IllegalArgumentException(
                    (keyForError.length() == 1 ? "Option -" : "Option --") + keyForError + " requires a value");
        }
        return argv[i + 1];
    }

    private static void putOption(Map<String, List<String>> opts, String key, String value) {
        opts.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
    }
}
