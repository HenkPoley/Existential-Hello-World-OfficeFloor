package io.github.henkpoley.greetings;

import java.util.ArrayList;
import java.util.List;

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

    /** Nobody sees the permits before the audit has been signed. */
    List<Permit> certifiedPermits() {
        require(certified, "The national audit has not been signed");
        return List.copyOf(permits);
    }

    int certifiedLedger() {
        require(certified, "The national audit has not been signed");
        return ledger;
    }

    private static void require(boolean valid, String reason) {
        if (!valid) throw new IllegalStateException(reason);
    }
}
