package io.github.henkpoley.greetings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

import static java.lang.Integer.rotateLeft;
import static java.lang.Integer.rotateRight;

/** Every stage of an application has its own type. Only the previous stage can create the next one. */
final class Paperwork {
    private static final int MAGIC = 0x48454c4f;
    private static final int QUORUM = 3;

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

    /** The request from the national office. The permit, if any, goes to the outbox. */
    record Application(Bureau bureau, boolean veto, Consumer<Permit> outbox) {
        Form prepare() { return new Form(this); }
    }

    /** A sealed form for a character that does not exist yet. */
    static final class Form {
        private final Application application;
        private final Bureau bureau;
        private final int magic;
        private final int serial;
        private final int payload;
        private final int colour;
        private final int seal;

        private Form(Application application) {
            this.application = application;
            bureau = application.bureau();
            magic = MAGIC;
            serial = 100000 + bureau.position();
            payload = rotateLeft(bureau.identity() ^ key(bureau.position()), 1) + 0x12345678;
            colour = bureau.colour();
            seal = calculateSeal();
        }

        private int calculateSeal() {
            int value = rotateLeft(MAGIC ^ serial, 1);
            value = rotateLeft(value ^ payload, 1);
            value = rotateLeft(value ^ bureau.position(), 1);
            value = rotateLeft(value ^ colour, 1);
            return rotateLeft(value ^ bureau.jurisdiction.code, 1);
        }

        // Nobody can alter a form any more. The committee checks anyway.
        private boolean genuine() {
            return magic == MAGIC && serial == 100000 + bureau.position()
                    && colour >= 0 && colour <= 255 && seal == calculateSeal();
        }

        Provisional grantProvisionalExistence() {
            require(genuine(), "Unrecognised form");
            return new Provisional(this);
        }

        private void require(boolean valid, String reason) {
            if (!valid) throw new IllegalStateException(onRecord(reason));
        }

        private String onRecord(String reason) {
            return bureau.office + " (office " + bureau.number() + ") - " + reason;
        }
    }

    static final class Provisional {
        private final Form form;

        private Provisional(Form form) { this.form = form; }

        Hearing convene() { return new Hearing(form); }
    }

    /** The ballot box is the only mutable paperwork. Five teams may arrive in any order. */
    static final class Hearing {
        private final Form form;
        private final Map<Member, Vote> votes = new EnumMap<>(Member.class);

        private Hearing(Form form) { this.form = form; }

        synchronized void vote(Member member) {
            form.require(!votes.containsKey(member), "Invalid ballot");
            Vote vote = Vote.AYE;
            if (!form.genuine() || (form.application.veto() && member == Member.CHAIR)) {
                vote = Vote.NAY;
            } else if (member == Member.STILL_LOOKING_FOR_THE_AGENDA) {
                vote = Vote.ABSTAIN;
            }
            votes.put(member, vote);
        }

        private int count(Vote vote) {
            return Collections.frequency(votes.values(), vote);
        }

        synchronized Recognised recognise() throws MotionRejectedException {
            var minutes = new Minutes(count(Vote.AYE), count(Vote.NAY), count(Vote.ABSTAIN));
            if (!minutes.passed()) {
                throw new MotionRejectedException(form.onRecord("Motion rejected (" + minutes.ayes()
                        + " in favour, " + minutes.nays() + " against, " + minutes.abstentions() + " abstaining)"));
            }
            return new Recognised(form, minutes);
        }
    }

    static final class Recognised {
        private final Form form;
        private final Minutes minutes;

        private Recognised(Form form, Minutes minutes) {
            this.form = form;
            this.minutes = minutes;
        }

        Approved approve() {
            form.require(form.genuine(), "Approval refused");
            return new Approved(form, minutes);
        }
    }

    static final class Approved {
        private final Form form;
        private final Minutes minutes;

        private Approved(Form form, Minutes minutes) {
            this.form = form;
            this.minutes = minutes;
        }

        IrrevocablyPrintable authorise() { return new IrrevocablyPrintable(form, minutes); }
    }

    static final class IrrevocablyPrintable {
        private final Form form;
        private final Minutes minutes;

        private IrrevocablyPrintable(Form form, Minutes minutes) {
            this.form = form;
            this.minutes = minutes;
        }

        void issuePermit() {
            Bureau bureau = form.bureau;
            int glyph = rotateRight(form.payload - 0x12345678, 1) ^ key(bureau.position());
            form.require(glyph >= 0 && glyph <= 127, "Character outside jurisdiction");
            form.application.outbox().accept(new Permit(bureau, glyph, form.colour,
                    receiptFor(glyph, bureau.position(), form.colour), minutes));
        }
    }

    private Paperwork() { }
}
