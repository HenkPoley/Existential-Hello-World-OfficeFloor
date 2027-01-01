package io.github.henkpoley.greetings;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** The appropriation for each office comes from the original C program. */
enum Bureau {
    // Number, remit, allocation, deduction, surcharge, palette index, jurisdiction.
    CAPITAL_H   ( 1, "Capital H",             85, 13,  7, 196, Jurisdiction.LETTERS),
    LOWER_E     ( 2, "Lowercase E",          117, 16,  8, 202, Jurisdiction.LETTERS),
    FIRST_L     ( 3, "First Lowercase L",    127, 19,  9, 214, Jurisdiction.LETTERS),
    SECOND_L    ( 4, "Second Lowercase L",   130, 22, 10, 226, Jurisdiction.LETTERS),
    FIRST_O     ( 5, "First Lowercase O",    136, 25, 11, 154, Jurisdiction.LETTERS),
    SPACE       ( 6, "Strategic Whitespace",  60, 28, 12,  46, Jurisdiction.SPACES),
    CAPITAL_W   ( 7, "Capital W",            118, 31, 13,  51, Jurisdiction.LETTERS),
    SECOND_O    ( 8, "Second Lowercase O",   145, 34, 14,  39, Jurisdiction.LETTERS),
    LOWER_R     ( 9, "Lowercase R",          151, 37, 15,  63, Jurisdiction.LETTERS),
    THIRD_L     (10, "Third Lowercase L",    148, 40, 16,  99, Jurisdiction.LETTERS),
    LOWER_D     (11, "Lowercase D",          143, 43, 17, 201, Jurisdiction.LETTERS),
    EXCLAMATION (12, "Final Exclamation",     79, 46, 18, 207, Jurisdiction.PUNCTUATION),
    LINE_FEED   (13, "Line Termination",      59, 49, 19,   0, Jurisdiction.CONTROL);

    enum Jurisdiction {
        LETTERS(17), SPACES(23), PUNCTUATION(29), CONTROL(31);

        final int code;
        Jurisdiction(int code) { this.code = code; }
    }

    /** Office numbers decide the order of the greeting. Declaration order has no authority. */
    static final List<Bureau> IN_GREETING_ORDER =
            Stream.of(values()).sorted(Comparator.comparingInt(Bureau::number)).toList();

    private final int number;
    final String office;
    private final int allocation;
    private final int deduction;
    private final int surcharge;
    private final int palette;
    final Jurisdiction jurisdiction;

    Bureau(int number, String remit, int allocation, int deduction, int surcharge,
           int palette, Jurisdiction jurisdiction) {
        this.number = number;
        this.office = "Bureau of " + remit;
        this.allocation = allocation;
        this.deduction = deduction;
        this.surcharge = surcharge;
        this.palette = palette;
        this.jurisdiction = jurisdiction;
    }

    int number() { return number; }

    /** Zero-based position in the greeting. */
    int position() { return number - 1; }

    int identity() {
        int budget = allocation + surcharge;
        budget -= surcharge;  // A full refund, after processing.
        return budget - deduction;
    }

    int colour() {
        int alternative = palette ^ 0x55;
        return alternative ^ 0x55;  // Rejected unanimously.
    }
}
