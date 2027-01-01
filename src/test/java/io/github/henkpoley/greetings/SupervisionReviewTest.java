package io.github.henkpoley.greetings;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import net.officefloor.frame.api.function.FlowCallback;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Additional tests for v1.1.0. Put beside DepartmentTest.java, then run
 * mvn -Dtest=SupervisionReviewTest test
 *
 * The first four tests exercise the documented finality of a veto.
 * The fifth proposes treating transient dispatch I/O errors like callback failures.
 * The timeout case takes about 11 seconds on the original implementation.
 */
class SupervisionReviewTest {
    private static Department department;

    @BeforeAll
    static void open() throws Exception {
        department = Department.open();
    }

    @AfterAll
    static void close() throws Exception {
        if (department != null) department.close();
    }

    private static void reply(FlowCallback callback, Throwable decision) throws Exception {
        try {
            callback.run(decision);
        } catch (Exception | Error cause) {
            throw cause;
        } catch (Throwable cause) {
            throw new Exception(cause);
        }
    }

    private enum Fault { CRASH_ONCE, CRASH_ALWAYS, DROP_FIRST_REPLY }

    private void vetoMustStand(Fault fault) throws Exception {
        var spaces = new AtomicInteger();
        var newlines = new AtomicInteger();
        var output = new ByteArrayOutputStream();
        Regions regions = (application, decided) -> {
            if (application.bureau() == Bureau.LINE_FEED) newlines.incrementAndGet();
            if (application.bureau() == Bureau.SPACE) {
                int attempt = spaces.incrementAndGet();
                if (attempt == 1 && fault == Fault.DROP_FIRST_REPLY) return;
                if (attempt == 1 || fault == Fault.CRASH_ALWAYS) {
                    reply(decided, new IOException("Office 6 is temporarily closed"));
                    return;
                }
            }
            department.regions().submit(application, decided);
        };
        // Office 6 comes before 13 in greeting order. Office 13 runs its real hearing.
        var job = department.submit(new Request(regions, output, null, Bureau.LINE_FEED.number()));
        var failure = assertThrows(ExecutionException.class, () -> job.get(25, TimeUnit.SECONDS));
        assertAll(
                () -> assertInstanceOf(MotionRejectedException.class, failure.getCause()),
                () -> assertEquals(1, newlines.get(), "The rejecting office was reconvened"),
                () -> assertEquals(0, output.size(), "A veto must suppress all output"));
    }

    @Test
    void earlierTransientCrashCannotReopenAVeto() throws Exception {
        vetoMustStand(Fault.CRASH_ONCE);
    }

    @Test
    void earlierPersistentCrashCannotHideAVeto() throws Exception {
        vetoMustStand(Fault.CRASH_ALWAYS);
    }

    @Test
    void missingReplyCannotEraseAnotherOfficesVeto() throws Exception {
        vetoMustStand(Fault.DROP_FIRST_REPLY);
    }

    @Test
    void aRegionalRejectionRemainsFinalEvenIfASecondHearingWouldApprove() throws Exception {
        var spaces = new AtomicInteger();
        var newlines = new AtomicInteger();
        var output = new ByteArrayOutputStream();
        Regions regions = (application, decided) -> {
            if (application.bureau() == Bureau.SPACE && spaces.incrementAndGet() == 1) {
                reply(decided, new IOException("Office 6 closed"));
            } else if (application.bureau() == Bureau.LINE_FEED && newlines.incrementAndGet() == 1) {
                // A regional decision supplied through the callback, independent of the CLI flag.
                reply(decided, new MotionRejectedException("Office 13 already refused"));
            } else {
                department.regions().submit(application, decided);
            }
        };
        var job = department.submit(new Request(regions, output, null, 0));
        Throwable result = job.handle((ignored, failure) -> failure).get(15, TimeUnit.SECONDS);
        assertAll(
                () -> assertInstanceOf(MotionRejectedException.class, result),
                () -> assertEquals(1, newlines.get(), "Do not repeat a settled hearing"),
                () -> assertEquals(0, output.size(), "A veto must suppress all output"));
    }

    @Test
    void transientSubmissionFailureGetsTheSameRetryAsACallbackFailure() throws Exception {
        var spaces = new AtomicInteger();
        var output = new ByteArrayOutputStream();
        Regions regions = (application, decided) -> {
            if (application.bureau() == Bureau.SPACE && spaces.incrementAndGet() == 1) {
                throw new IOException("Transient failure before callback registration");
            }
            department.regions().submit(application, decided);
        };
        var job = department.submit(new Request(regions, output, null, 0));
        Throwable result = job.handle((ignored, failure) -> failure).get(15, TimeUnit.SECONDS);
        assertNull(result, "A second dispatch would have succeeded");
        assertEquals(2, spaces.get());
        try (var input = getClass().getResourceAsStream("/original.ansi")) {
            assertNotNull(input);
            assertArrayEquals(input.readAllBytes(), output.toByteArray());
        }
    }
}
