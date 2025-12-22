package logs.parser;

import java.util.*;

public final class ArgParser {
    public static final String OPT_PATH = "path";
    public static final String OPT_FORMAT = "format";
    public static final String OPT_OUTPUT = "output";
    public static final String OPT_FROM = "from";
    public static final String OPT_TO = "to";

    private static final Map<String, OptionDescriptor> BY_LONG = new HashMap<>();
    private static final Map<String, OptionDescriptor> BY_SHORT = new HashMap<>();
    private static final Set<String> ALLOWED_KEYS;

    static {
        for (OptionDescriptor d : OptionDescriptor.values()) {
            BY_LONG.put(d.longName, d);
            if (d.shortName != null) {
                BY_SHORT.put(d.shortName, d);
            }
        }
        Set<String> keys = new LinkedHashSet<>();
        for (OptionDescriptor d : OptionDescriptor.values()) {
            keys.add(d.longName);
        }
        ALLOWED_KEYS = Collections.unmodifiableSet(keys);
    }

    private ArgParser() {
    }

    public static Set<String> allowedKeys() {
        return ALLOWED_KEYS;
    }

    public static Parsed parse(String[] argv) {
        Map<String, List<String>> opts = new LinkedHashMap<>();
        OptionDescriptor lastOption = null;

        for (int i = 0; i < argv.length; i++) {
            String token = argv[i];

            if (token.startsWith("--")) {
                String body = token.substring(2);
                int idx = body.indexOf('=');

                String keyPart;
                String value;
                if (idx >= 0) {
                    keyPart = body.substring(0, idx);
                    value = body.substring(idx + 1);
                } else {
                    keyPart = body;
                    value = extractValue(argv, i, "--" + body);
                    i++;
                }

                String key = keyPart.toLowerCase(Locale.ROOT);
                OptionDescriptor desc = BY_LONG.get(key);
                if (desc == null) {
                    throw new IllegalArgumentException("Unknown option --" + key);
                }

                putOption(opts, desc.longName, value);
                lastOption = desc;
                continue;
            }

            if (token.startsWith("-") && token.length() > 1) {
                String body = token.substring(1);

                String shortFlag = body.substring(0, 1);
                OptionDescriptor desc = BY_SHORT.get(shortFlag);
                if (desc == null) {
                    throw new IllegalArgumentException("Unknown option -" + shortFlag);
                }

                String value;
                if (body.length() > 1) {
                    if (body.charAt(1) == '=') {
                        value = body.substring(2);
                    } else {
                        value = body.substring(1);
                    }
                    if (value.isEmpty()) {
                        value = extractValue(argv, i, "-" + shortFlag);
                        i++;
                    }
                } else {
                    value = extractValue(argv, i, "-" + shortFlag);
                    i++;
                }

                putOption(opts, desc.longName, value);
                lastOption = desc;
                continue;
            }

            if (lastOption == OptionDescriptor.PATH) {
                putOption(opts, lastOption.longName, token);
                continue;
            }

            throw new IllegalArgumentException("Unexpected argument: " + token);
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
