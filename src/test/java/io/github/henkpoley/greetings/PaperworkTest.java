package io.github.henkpoley.greetings;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import io.github.henkpoley.greetings.Paperwork.Member;
import io.github.henkpoley.greetings.Paperwork.Permit;

class PaperworkTest {
    private static Permit approve(Bureau bureau) {
        var p = new Paperwork(bureau, false);
        p.prepare();
        p.grantProvisionalExistence();
        for (Member seat : Member.values()) p.vote(seat);
        p.recognise();
        p.approve();
        p.authorise();
        p.issuePermit();
        return p.permit();
    }

    @Test
    void noDuplicateVotesOrShortcuts() {
        var p = new Paperwork(Bureau.SPACE, false);
        assertThrows(IllegalStateException.class, p::grantProvisionalExistence);
        p.prepare();
        p.grantProvisionalExistence();
        p.vote(Member.CHAIR);
        assertThrows(IllegalStateException.class, () -> p.vote(Member.CHAIR));
        assertThrows(MotionRejectedException.class, p::recognise);
        assertThrows(IllegalStateException.class, p::authorise);
        assertThrows(IllegalStateException.class, p::issuePermit);
    }

    @Test
    void officeNumbersCoverTheGreetingWithoutGapsOrDuplicates() {
        for (int i = 0; i < Bureau.values().length; i++) {
            assertEquals(i, Bureau.IN_GREETING_ORDER.get(i).position());
        }
    }

    @Test
    void everyReceiptAgreesWithTheOriginalCArchive() {
        int[] receipts = {0x516073d2, 0xa2c6eb16, 0x4993da39, 0x9329bc4e,
                          0x265580b7, 0x50ad0982, 0xa55c177f, 0x4abe3336,
                          0x99826b7f, 0x330adbe8, 0x661bbaad, 0xd0397def};
        for (int i = 0; i < receipts.length; i++) {
            assertEquals(receipts[i], approve(Bureau.IN_GREETING_ORDER.get(i)).receipt());
        }
    }

    @Test
    void missingOrCorruptedPermitsFailClosed() {
        var archive = new NationalArchive();
        Permit good = approve(Bureau.CAPITAL_H);
        Permit corrupted = new Permit(good.bureau(), good.glyph(), good.colour(), good.receipt() + 1, good.minutes());
        assertThrows(IllegalStateException.class, () -> archive.file(corrupted));
        assertThrows(IllegalStateException.class, () -> archive.file(approve(Bureau.SECOND_L)));
        archive.file(good);
        assertThrows(IllegalStateException.class, archive::audit);
        var output = new ByteArrayOutputStream();
        assertThrows(IllegalStateException.class, () -> archive.publish(output, null));
        assertEquals(0, output.size());
    }

    @Test
    void duplicateInkIsCaughtAtTheAuditEvenWithAConsistentReceipt() {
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
        assertThrows(IllegalStateException.class, () -> archive.publish(new ByteArrayOutputStream(), null));
    }
}
