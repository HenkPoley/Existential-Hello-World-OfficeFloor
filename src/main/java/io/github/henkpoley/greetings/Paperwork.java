package io.github.henkpoley.greetings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import static java.lang.Integer.rotateLeft;
import static java.lang.Integer.rotateRight;

/** One instance travels between managed functions for a single application. */
final class Paperwork {
    private static final int MAGIC = 0x48454c4f;
    private static final int QUORUM = 3;

    enum Status { NOT_YET_EXISTING, PROVISIONAL, RECOGNISED, APPROVED, IRREVOCABLY_PRINTABLE }
    enum Member { CHAIR, SECRETARY, TREASURER, DELEGATE, STILL_LOOKING_FOR_THE_AGENDA }
    enum Vote { AYE, NAY, ABSTAIN }

    record Minutes(int ayes, int nays, int abstentions) {
        boolean passed() {
            return ayes >= QUORUM && nays == 0 && ayes + nays + abstentions == Member.values().length;
        }
    }

    record Permit(Bureau bureau, int glyph, int colour, int receipt, Minutes minutes) {
        boolean hasValidReceipt() {
            return receipt == receiptFor(glyph, bureau.position(), colour);
        }
    }

    private final Bureau bureau;
    private final boolean veto;
    private final Map<Member, Vote> votes = new EnumMap<>(Member.class);
    private Status status = Status.NOT_YET_EXISTING;
    private int magic, serial, payload, colour, seal;
    private Minutes minutes;
    private Permit permit;

    Paperwork(Bureau bureau, boolean veto) {
        this.bureau = bureau;
        this.veto = veto;
    }

    // Java int arithmetic wraps at 32 bits, matching uint32_t in the C original.
    private static int key(int position) {
        int value = 0x13579bdf;
        for (int i = 0; i <= position; i++) {
            value = (rotateLeft(value, 1) ^ 0x01010101) + 0x01020304;
        }
        return value;
    }

    static int receiptFor(int glyph, int position, int colour) {
        return rotateLeft(glyph ^ key(position), 1) ^ colour;
    }

    private int calculateSeal() {
        int value = rotateLeft(MAGIC ^ serial, 1);
        value = rotateLeft(value ^ payload, 1);
        value = rotateLeft(value ^ bureau.position(), 1);
        value = rotateLeft(value ^ colour, 1);
        return rotateLeft(value ^ bureau.jurisdiction.code, 1);
    }

    private boolean genuine() {
        return magic == MAGIC && serial == 100000 + bureau.position()
                && colour >= 0 && colour <= 255 && seal == calculateSeal();
    }

    void prepare() {
        require(status == Status.NOT_YET_EXISTING && magic == 0, "Duplicate paperwork");
        magic = MAGIC;
        serial = 100000 + bureau.position();
        payload = rotateLeft(bureau.identity() ^ key(bureau.position()), 1) + 0x12345678;
        colour = bureau.colour();
        seal = calculateSeal();
    }

    void grantProvisionalExistence() {
        require(status == Status.NOT_YET_EXISTING && genuine(), "Unrecognised form");
        status = Status.PROVISIONAL;
    }

    // Five OfficeFloor teams may arrive in any order. Each has exactly one seat.
    synchronized void vote(Member member) {
        require(status == Status.PROVISIONAL && !votes.containsKey(member), "Invalid ballot");
        Vote vote = Vote.AYE;
        if (!genuine() || (veto && member == Member.CHAIR)) {
            vote = Vote.NAY;
        } else if (member == Member.STILL_LOOKING_FOR_THE_AGENDA) {
            vote = Vote.ABSTAIN;
        }
        votes.put(member, vote);
    }

    private int count(Vote vote) {
        return Collections.frequency(votes.values(), vote);
    }

    synchronized void recognise() {
        require(status == Status.PROVISIONAL, "Hearing out of order");
        minutes = new Minutes(count(Vote.AYE), count(Vote.NAY), count(Vote.ABSTAIN));
        if (!minutes.passed()) {
            throw new MotionRejectedException(onRecord("Motion rejected (" + minutes.ayes() + " in favour, "
                    + minutes.nays() + " against, " + minutes.abstentions() + " abstaining)"));
        }
        status = Status.RECOGNISED;
    }

    void approve() {
        require(status == Status.RECOGNISED && genuine(), "Approval refused");
        status = Status.APPROVED;
    }

    void authorise() {
        require(status == Status.APPROVED, "Existence must precede permission to print");
        status = Status.IRREVOCABLY_PRINTABLE;
    }

    void issuePermit() {
        require(status == Status.IRREVOCABLY_PRINTABLE && permit == null, "Unauthorised typography");
        int glyph = rotateRight(payload - 0x12345678, 1) ^ key(bureau.position());
        require(glyph >= 0 && glyph <= 127, "Character outside jurisdiction");
        permit = new Permit(bureau, glyph, colour, receiptFor(glyph, bureau.position(), colour), minutes);
    }

    Permit permit() {
        require(permit != null, "Missing printing permit");
        return permit;
    }

    private void require(boolean valid, String reason) {
        if (!valid) {
            throw new IllegalStateException(onRecord(reason));
        }
    }

    private String onRecord(String reason) {
        return bureau.office + " (office " + bureau.number() + ") — " + reason;
    }
}
