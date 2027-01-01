package io.github.henkpoley.greetings;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import io.github.henkpoley.greetings.Paperwork.Application;
import io.github.henkpoley.greetings.Paperwork.Hearing;
import io.github.henkpoley.greetings.Paperwork.Member;
import io.github.henkpoley.greetings.Paperwork.Permit;

class PaperworkTest {
    private static Hearing convene(Bureau bureau, Consumer<Permit> outbox) {
        return new Application(bureau, false, outbox).prepare().grantProvisionalExistence().convene();
    }

    private static Permit approve(Bureau bureau) throws MotionRejectedException {
        var outbox = new ArrayList<Permit>();
        var hearing = convene(bureau, outbox::add);
        for (Member seat : Member.values()) hearing.vote(seat);
        hearing.recognise().approve().authorise().issuePermit();
        assertEquals(1, outbox.size());
        return outbox.get(0);
    }

    // Skipping a stage no longer compiles, so only the ballot box needs a runtime check.
    @Test
    void noDuplicateVotesOrMissingQuorum() {
        var hearing = convene(Bureau.SPACE, permit -> fail("No permit was authorised"));
        hearing.vote(Member.CHAIR);
        assertThrows(IllegalStateException.class, () -> hearing.vote(Member.CHAIR));
        assertThrows(MotionRejectedException.class, hearing::recognise);
    }

    @Test
    void aLostPermitNamesTheOfficeThatLostIt() {
        var ex = assertThrows(IllegalStateException.class, () -> new Replies().permitFrom(Bureau.SPACE));
        assertEquals("Bureau of Strategic Whitespace lost its printing permit", ex.getMessage());
    }

    @Test
    void aLateFailureCannotOverruleAPermit() throws Exception {
        var replies = new Replies();
        Permit permit = approve(Bureau.SPACE);
        int attempt = replies.startAttempt();
        replies.grant(Bureau.SPACE, permit);
        replies.fail(Bureau.SPACE, attempt, new IllegalStateException("An abandoned attempt"));
        replies.fail(Bureau.SPACE, attempt, new MotionRejectedException("Too late"));
        assertSame(permit, replies.permitFrom(Bureau.SPACE));
    }

    @Test
    void aLateCrashBelongsToItsOwnAttempt() {
        var replies = new Replies();
        int abandoned = replies.startAttempt();
        replies.startAttempt();
        replies.fail(Bureau.SPACE, abandoned, new IllegalStateException("An abandoned attempt"));
        var ex = assertThrows(IllegalStateException.class, () -> replies.permitFrom(Bureau.SPACE));
        assertTrue(ex.getMessage().contains("lost its printing permit"));
    }

    @Test
    void aVetoSurvivesARestartAndALaterPermit() throws Exception {
        var replies = new Replies();
        replies.fail(Bureau.SPACE, replies.startAttempt(), new MotionRejectedException("No"));
        replies.startAttempt();
        replies.grant(Bureau.SPACE, approve(Bureau.SPACE));
        assertEquals(12, replies.undecided().size());
        assertThrows(MotionRejectedException.class, replies::requireNoVeto);
    }

    @Test
    void officeNumbersCoverTheGreetingWithoutGapsOrDuplicates() {
        for (int i = 0; i < Bureau.values().length; i++) {
            assertEquals(i, Bureau.IN_GREETING_ORDER.get(i).position());
        }
    }

    @Test
    void everyReceiptAgreesWithTheOriginalCArchive() throws Exception {
        int[] receipts = {0x516073d2, 0xa2c6eb16, 0x4993da39, 0x9329bc4e,
                          0x265580b7, 0x50ad0982, 0xa55c177f, 0x4abe3336,
                          0x99826b7f, 0x330adbe8, 0x661bbaad, 0xd0397def};
        for (int i = 0; i < receipts.length; i++) {
            assertEquals(receipts[i], approve(Bureau.IN_GREETING_ORDER.get(i)).receipt());
        }
    }

    @Test
    void missingOrCorruptedPermitsFailClosed() throws Exception {
        var archive = new NationalArchive();
        Permit good = approve(Bureau.CAPITAL_H);
        Permit corrupted = new Permit(good.bureau(), good.glyph(), good.colour(), good.receipt() + 1, good.minutes());
        assertThrows(IllegalStateException.class, () -> archive.file(corrupted));
        assertThrows(IllegalStateException.class, () -> archive.file(approve(Bureau.SECOND_L)));
        archive.file(good);
        assertThrows(IllegalStateException.class, archive::audit);
        assertThrows(IllegalStateException.class, archive::certifiedPermits);
        assertThrows(IllegalStateException.class, archive::certifiedLedger);
    }

    @Test
    void duplicateInkIsCaughtAtTheAuditEvenWithAConsistentReceipt() throws Exception {
        var archive = new NationalArchive();
        for (Bureau bureau : Bureau.IN_GREETING_ORDER) {
            Permit permit = approve(bureau);
            if (bureau == Bureau.LOWER_E) {
                int ink = Bureau.CAPITAL_H.colour();
                int receipt = Paperwork.receiptFor(permit.glyph(), bureau.position(), ink);
                permit = new Permit(bureau, permit.glyph(), ink, receipt, permit.minutes());
            }
            archive.file(permit);
        }
        assertThrows(IllegalStateException.class, archive::audit);
        assertThrows(IllegalStateException.class, archive::certifiedPermits);
    }
}
