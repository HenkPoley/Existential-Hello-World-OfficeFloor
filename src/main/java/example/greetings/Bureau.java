package example.greetings;

/** The appropriation for each office comes from the original C program. */
enum Bureau {
    CAPITAL_H   ("Capital H",             85, 196, Jurisdiction.LETTERS),
    LOWER_E     ("Lowercase E",          117, 202, Jurisdiction.LETTERS),
    FIRST_L     ("First Lowercase L",    127, 214, Jurisdiction.LETTERS),
    SECOND_L    ("Second Lowercase L",   130, 226, Jurisdiction.LETTERS),
    FIRST_O     ("First Lowercase O",    136, 154, Jurisdiction.LETTERS),
    SPACE       ("Strategic Whitespace",  60,  46, Jurisdiction.SPACES),
    CAPITAL_W   ("Capital W",            118,  51, Jurisdiction.LETTERS),
    SECOND_O    ("Second Lowercase O",   145,  39, Jurisdiction.LETTERS),
    LOWER_R     ("Lowercase R",          151,  63, Jurisdiction.LETTERS),
    THIRD_L     ("Third Lowercase L",    148,  99, Jurisdiction.LETTERS),
    LOWER_D     ("Lowercase D",          143, 201, Jurisdiction.LETTERS),
    EXCLAMATION ("Final Exclamation",     79, 207, Jurisdiction.PUNCTUATION),
    LINE_FEED   ("Line Termination",      59,   0, Jurisdiction.CONTROL);

    enum Jurisdiction {
        LETTERS(17), SPACES(23), PUNCTUATION(29), CONTROL(31);

        final int code;
        Jurisdiction(int code) { this.code = code; }
    }

    final String office;
    private final int allocation;
    private final int palette;
    final Jurisdiction jurisdiction;

    Bureau(String remit, int allocation, int palette, Jurisdiction jurisdiction) {
        this.office = "Bureau of " + remit;
        this.allocation = allocation;
        this.palette = palette;
        this.jurisdiction = jurisdiction;
    }

    int number() { return ordinal() + 1; }

    int identity() {
        int surcharge = 7 + ordinal();
        int budget = allocation + surcharge;
        budget -= surcharge;  // A full refund, after processing.
        return budget - (13 + 3 * ordinal());
    }

    int colour() {
        int alternative = palette ^ 0x55;
        return alternative ^ 0x55;  // Rejected unanimously.
    }
}
