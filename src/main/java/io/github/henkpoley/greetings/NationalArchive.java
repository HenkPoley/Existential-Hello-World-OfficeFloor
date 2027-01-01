package io.github.henkpoley.greetings;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import io.github.henkpoley.greetings.Paperwork.Permit;

/** The process owns the archive. No two greetings share a ledger or a permit. */
final class NationalArchive {
    private final List<Permit> permits = new ArrayList<>();
    private int ledger;
    private boolean certified;

    void file(Permit permit) {
        require(!certified, "The archive is closed");
        require(permits.size() == permit.bureau().position(), "A character jumped the queue");
        require(permit.hasValidReceipt(), "Receipt rejected on arrival");
        permits.add(permit);
        // Keep the twelve-character ledger comparable with the C version.
        if (permit.bureau() != Bureau.LINE_FEED) {
            ledger = Integer.rotateLeft(ledger, 1) ^ permit.receipt();
        }
    }

    void audit() {
        require(permits.size() == Bureau.values().length, "The greeting is incomplete");
        int check = 0;
        var colours = new boolean[256];
        for (int i = 0; i < permits.size(); i++) {
            Permit permit = permits.get(i);
            Bureau bureau = permit.bureau();
            require(bureau.position() == i && permit.hasValidReceipt(), "Invalid archive entry");
            require(permit.minutes().passed(), "Committee approval missing");
            if (bureau == Bureau.LINE_FEED) {
                require(permit.glyph() == '\n' && permit.colour() == 0, "Invalid line terminator");
                continue;
            }
            int colour = permit.colour();
            require(colour >= 0 && colour <= 255 && !colours[colour], "Colour already allocated or invalid");
            colours[colour] = true;
            require(permit.glyph() == bureau.identity() && colour == bureau.colour(), "Permit outside jurisdiction");
            check = Integer.rotateLeft(check, 1) ^ permit.receipt();
        }
        require(check == ledger, "The ledger disagrees with itself");
        certified = true;
    }

    void discard() {
        permits.clear();
        ledger = 0;
        certified = false;
    }

    void publish(OutputStream output, PrintStream minutes) throws IOException {
        require(certified, "The national audit has not been signed");
        StringBuilder text = new StringBuilder();
        if (minutes != null) {
            minutes.println("DEPARTMENT OF EXISTENTIAL PROGRAMMING");
            minutes.println("No.  Office                               Aye Nay Abs  Ink  Receipt");
        }
        for (Permit permit : permits) {
            boolean newline = permit.bureau() == Bureau.LINE_FEED;
            if (!newline) text.append("\033[38;5;").append(permit.colour()).append('m');
            text.append((char) permit.glyph());
            if (!newline) text.append("\033[0m");
            if (minutes != null) {
                var votes = permit.minutes();
                minutes.printf(Locale.ROOT, "%02d   %-36s %3d %3d %3d  %3s  %08x%n",
                        permit.bureau().number(), permit.bureau().office,
                        votes.ayes(), votes.nays(), votes.abstentions(),
                        newline ? "–" : Integer.toString(permit.colour()), permit.receipt());
            }
        }
        if (minutes != null) {
            int ballots = permits.stream().map(Permit::minutes)
                    .mapToInt(m -> m.ayes() + m.nays() + m.abstentions()).sum();
            minutes.println("Audit passed. " + permits.size() + " permits, " + ballots
                    + " ballots. Greeting ledger 0x" + HexFormat.of().toHexDigits(ledger) + ".");
            minutes.println("The newline is authorised. Member five is still looking for the agenda.");
        }
        output.write(text.toString().getBytes(StandardCharsets.US_ASCII));
        output.flush();
        if (output instanceof PrintStream stream && stream.checkError()) {
            throw new IOException("The Office of Printing could not write to stdout");
        }
    }

    private static void require(boolean valid, String reason) {
        if (!valid) throw new IllegalStateException(reason);
    }
}
