package io.github.henkpoley.greetings;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.officefloor.frame.api.function.FlowCallback;
import net.officefloor.frame.api.manage.OfficeFloor;

class DepartmentTest {
    private static Department department;
    private static byte[] original;

    @BeforeAll
    static void open() throws Exception {
        try (var input = DepartmentTest.class.getResourceAsStream("/original.ansi")) {
            assertNotNull(input);
            original = input.readAllBytes();
            assertEquals(188, original.length);
        }
        department = Department.open();
    }

    @AfterAll
    static void close() throws Exception {
        if (department != null) department.close();
    }

    @Test
    void theOfficesAndHearingsActuallyExist() throws Exception {
        OfficeFloor floor = department.floor();
        assertEquals(14, floor.getOfficeNames().length);
        // OfficeFloor adds a cleanup function of its own. Count only the steps in our YAML.
        long functions = Arrays.stream(floor.getOffice(Department.NATIONAL).getFunctionNames())
                .filter(name -> name.startsWith("procedure.")).count();
        for (Bureau bureau : Bureau.values()) {
            var names = Arrays.asList(floor.getOffice(bureau.office).getFunctionNames());
            functions += names.size();
            for (var type : Seats.ALL) {
                String seat = type.getSimpleName();
                String ballot = "procedure." + seat.substring(0, 1).toLowerCase() + seat.substring(1) + ".procedure";
                assertTrue(names.contains(ballot), ballot);
            }
            assertTrue(names.contains("procedure.hearing.procedure"));
            assertTrue(names.contains("procedure.permit.procedure"));
        }
        assertEquals(161, functions);
        assertTrue(Arrays.asList(floor.getOffice(Department.NATIONAL).getObjectNames())
                .contains("Office of Actually Doing the Thing.archive"));
    }

    @Test
    void stdoutMatchesTheCProgramAndTheLedgerSurvivesPorting() throws Exception {
        var stdout = new ByteArrayOutputStream();
        var report = new ByteArrayOutputStream();
        try (var minutes = new PrintStream(report, true, StandardCharsets.UTF_8)) {
            department.submit(stdout, minutes, 0).get(15, TimeUnit.SECONDS);
        }
        assertArrayEquals(original, stdout.toByteArray());
        var text = report.toString(StandardCharsets.UTF_8);
        assertTrue(text.chars().allMatch(c -> c < 128), "The minutes must survive an ASCII terminal");
        assertTrue(text.contains("13 permits, 65 ballots"));
        assertTrue(text.contains("0x0bef2f7e"));
        assertTrue(text.contains("Bureau of Strategic Whitespace"));
        assertTrue(text.contains("Bureau of Line Termination"));
        assertEquals(13, text.lines().filter(line -> line.matches(".*\\s4\\s+0\\s+1\\s+.*")).count());
    }

    @Test
    void vetoAtAnyOfficeSuppressesTheWholeGreeting() throws Exception {
        for (Bureau bureau : Bureau.values()) {
            var stdout = new ByteArrayOutputStream();
            var job = department.submit(stdout, null, bureau.number());
            var ex = assertThrows(ExecutionException.class, () -> job.get(15, TimeUnit.SECONDS));
            assertInstanceOf(MotionRejectedException.class, ex.getCause());
            assertTrue(ex.getCause().getMessage().contains(bureau.office));
            assertTrue(ex.getCause().getMessage().contains("3 in favour, 1 against, 1 abstaining"));
            assertEquals(0, stdout.size());
        }
    }

    @Test
    void concurrentGreetingsKeepIndependentArchives() throws Exception {
        record Attempt(ByteArrayOutputStream output, CompletableFuture<Void> done, boolean denied) {}
        var attempts = new ArrayList<Attempt>();
        for (int i = 0; i < 16; i++) {
            var output = new ByteArrayOutputStream();
            boolean denied = i % 4 == 0;
            attempts.add(new Attempt(output, department.submit(output, null, denied ? 6 : 0), denied));
        }
        for (var attempt : attempts) {
            if (attempt.denied()) {
                var ex = assertThrows(ExecutionException.class, () -> attempt.done().get(15, TimeUnit.SECONDS));
                assertTrue(ex.getCause().getMessage().contains("Strategic Whitespace"));
                assertEquals(0, attempt.output().size());
            } else {
                attempt.done().get(15, TimeUnit.SECONDS);
                assertArrayEquals(original, attempt.output().toByteArray());
            }
        }
    }

    @Test
    void printerFailuresReachTheCallingProcess() throws Exception {
        var faulty = new OutputStream() {
            @Override public void write(int b) throws IOException { throw new IOException("Out of ink"); }
        };
        var job = department.submit(faulty, null, 0);
        var ex = assertThrows(ExecutionException.class, () -> job.get(15, TimeUnit.SECONDS));
        assertInstanceOf(IOException.class, ex.getCause());
        assertEquals("Out of ink", ex.getCause().getMessage());
    }

    /** Calls the real regions, except that Strategic Whitespace misbehaves the given number of times. */
    private static Regions unreliable(int times, AtomicInteger convened, FlowFault fault) {
        var left = new AtomicInteger(times);
        return (application, decided) -> {
            convened.incrementAndGet();
            if (application.bureau() == Bureau.SPACE && left.getAndDecrement() > 0) fault.strike(decided);
            else department.regions().submit(application, decided);
        };
    }

    private interface FlowFault { void strike(FlowCallback decided) throws Exception; }

    private static void crash(FlowCallback decided) throws Exception {
        try {
            decided.run(new IllegalStateException("The chair fell over"));
        } catch (Throwable ex) {
            throw new Exception(ex);
        }
    }

    @Test
    void theSupervisorRestartsOnlyTheOfficeThatCrashed() throws Exception {
        var stdout = new ByteArrayOutputStream();
        var convened = new AtomicInteger();
        department.submit(new Request(unreliable(1, convened, DepartmentTest::crash), stdout, null, 0))
                .get(15, TimeUnit.SECONDS);
        assertArrayEquals(original, stdout.toByteArray());
        assertEquals(14, convened.get());
    }

    @Test
    void theSupervisorGivesUpOnAnOfficeThatKeepsCrashing() {
        var stdout = new ByteArrayOutputStream();
        var convened = new AtomicInteger();
        var job = department.submit(new Request(unreliable(99, convened, DepartmentTest::crash), stdout, null, 0));
        var ex = assertThrows(ExecutionException.class, () -> job.get(15, TimeUnit.SECONDS));
        assertTrue(ex.getCause().getMessage().contains("gave up after 3 attempts"));
        assertTrue(ex.getCause().getMessage().contains("Strategic Whitespace"));
        assertEquals(0, stdout.size());
        assertEquals(15, convened.get());
    }

    @Test
    void theSupervisorRestartsAnOfficeThatNeverReplies() throws Exception {
        var stdout = new ByteArrayOutputStream();
        var convened = new AtomicInteger();
        department.submit(new Request(unreliable(1, convened, decided -> { }), stdout, null, 0))
                .get(25, TimeUnit.SECONDS);
        assertArrayEquals(original, stdout.toByteArray());
        assertEquals(14, convened.get());
    }

    @Test
    void aVetoIsNeverRetried() {
        var convened = new AtomicInteger();
        var job = department.submit(new Request(unreliable(0, convened, decided -> { }),
                new ByteArrayOutputStream(), null, 6));
        var ex = assertThrows(ExecutionException.class, () -> job.get(15, TimeUnit.SECONDS));
        assertInstanceOf(MotionRejectedException.class, ex.getCause());
        assertEquals(13, convened.get());
    }

    @Test
    void aDeputyVotesWhenTheChairIsStuck() throws Exception {
        // Ballots for these hearings block while this test holds their locks.
        var first = stuckHearing();
        var second = stuckHearing();
        var chair = department.floor().getOffice(Bureau.SPACE.office).getFunctionManager("procedure.chair.procedure");
        var stdout = new ByteArrayOutputStream();
        synchronized (first) {
            synchronized (second) {
                chair.invokeProcess(first, null);
                chair.invokeProcess(second, null);
                department.submit(stdout, null, 0).get(8, TimeUnit.SECONDS);
            }
        }
        assertArrayEquals(original, stdout.toByteArray());
    }

    private static Paperwork.Hearing stuckHearing() {
        return new Paperwork.Application(Bureau.SPACE, false, permit -> { }).prepare().grantProvisionalExistence().convene();
    }
}
