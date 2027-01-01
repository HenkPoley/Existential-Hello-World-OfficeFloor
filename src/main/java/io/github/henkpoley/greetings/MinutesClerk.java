package io.github.henkpoley.greetings;

import java.io.PrintStream;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import io.github.henkpoley.greetings.Paperwork.Minutes;
import io.github.henkpoley.greetings.Paperwork.Permit;

/** Writes down what the committees decided. The clerk uses ASCII, which every terminal can read. */
final class MinutesClerk {
    private final PrintStream record;

    MinutesClerk(PrintStream record) { this.record = record; }

    void record(List<Permit> permits, int ledger) {
        record.println("DEPARTMENT OF EXISTENTIAL PROGRAMMING");
        record.println("No.  Office                               Aye Nay Abs  Ink  Receipt");
        int ballots = 0;
        for (Permit permit : permits) {
            enter(permit);
            ballots += ballotsIn(permit.minutes());
        }
        record.println("Audit passed. " + permits.size() + " permits, " + ballots
                + " ballots. Greeting ledger 0x" + HexFormat.of().toHexDigits(ledger) + ".");
        record.println("The newline is authorised. Member five is still looking for the agenda.");
    }

    private void enter(Permit permit) {
        Bureau bureau = permit.bureau();
        Minutes votes = permit.minutes();
        String ink = bureau == Bureau.LINE_FEED ? "-" : Integer.toString(permit.colour());
        record.printf(Locale.ROOT, "%02d   %-36s %3d %3d %3d  %3s  %08x%n",
                bureau.number(), bureau.office,
                votes.ayes(), votes.nays(), votes.abstentions(), ink, permit.receipt());
    }

    private static int ballotsIn(Minutes votes) {
        return votes.ayes() + votes.nays() + votes.abstentions();
    }
}
