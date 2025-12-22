package logs.parser;

import java.util.List;
import java.util.Map;

public record Parsed(Map<String, List<String>> options) {}
