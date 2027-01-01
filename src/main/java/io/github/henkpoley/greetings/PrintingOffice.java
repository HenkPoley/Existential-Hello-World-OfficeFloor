package io.github.henkpoley.greetings;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import io.github.henkpoley.greetings.Paperwork.Permit;

/** Prints what the permits say. It has no opinion on whether they should exist. */
final class PrintingOffice {
    private static final String ESCAPE = "\033[";

    private final OutputStream output;

    PrintingOffice(OutputStream output) { this.output = output; }

    void publish(List<Permit> permits) throws IOException {
        StringBuilder greeting = new StringBuilder();
        for (Permit permit : permits) {
            greeting.append(typeset(permit));
        }
        output.write(greeting.toString().getBytes(StandardCharsets.US_ASCII));
        output.flush();
        if (output instanceof PrintStream stream && stream.checkError()) {
            throw new IOException("The Office of Printing could not write to stdout");
        }
    }

    private static String typeset(Permit permit) {
        char glyph = (char) permit.glyph();
        if (permit.bureau() == Bureau.LINE_FEED) {
            return String.valueOf(glyph);  // Newlines are issued without ink.
        }
        return ESCAPE + "38;5;" + permit.colour() + "m" + glyph + ESCAPE + "0m";
    }
}
