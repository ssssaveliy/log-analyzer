package logs.parser;

enum OptionDescriptor {
    PATH(ArgParser.OPT_PATH, "p", true),
    FORMAT(ArgParser.OPT_FORMAT, "f", false),
    OUTPUT(ArgParser.OPT_OUTPUT, "o", false),
    FROM(ArgParser.OPT_FROM, null, false),
    TO(ArgParser.OPT_TO, null, false);

    final String longName;
    final String shortName;
    final boolean multi;

    OptionDescriptor(String longName, String shortName, boolean multi) {
        this.longName = longName;
        this.shortName = shortName;
        this.multi = multi;
    }
}
