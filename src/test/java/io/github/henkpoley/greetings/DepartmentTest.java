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

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.officefloor.frame.api.manage.OfficeFloor;

class DepartmentTest {
    private static OfficeFloor floor;
    private static byte[] original;

    @BeforeAll
    static void open() throws Exception {
        try (var input = DepartmentTest.class.getResourceAsStream("/original.ansi")) {
            assertNotNull(input);
            original = input.readAllBytes();
            assertEquals(188, original.length);
        }
        floor = Department.build();
        floor.openOfficeFloor();
    }

    @AfterAll
    static void close() throws Exception {
        if (floor != null) floor.close();
    }

    @Test
    void theOfficesAndHearingsActuallyExist() throws Exception {
        assertEquals(14, floor.getOfficeNames().length);
        int functions = floor.getOffice(Department.NATIONAL).getFunctionNames().length;
        for (Bureau bureau : Bureau.values()) {
            var names = Arrays.asList(floor.getOffice(bureau.office).getFunctionNames());
            functions += names.size();
            assertEquals(5, names.stream().filter(name -> name.startsWith("Ballot of ")).count());
            assertTrue(names.contains("Hold hearing"));
            assertTrue(names.contains("Issue permit"));
        }
        assertEquals(159, functions);
        assertTrue(Arrays.asList(floor.getOffice(Department.NATIONAL).getObjectNames())
                .contains("National Greeting Archive"));
    }

    @Test
    void stdoutMatchesTheCProgramAndTheLedgerSurvivesPorting() throws Exception {
        var stdout = new ByteArrayOutputStream();
        var report = new ByteArrayOutputStream();
        try (var minutes = new PrintStream(report, true, StandardCharsets.UTF_8)) {
            Department.submit(floor, stdout, minutes, 0).get(15, TimeUnit.SECONDS);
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
            var job = Department.submit(floor, stdout, null, bureau.number());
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
            attempts.add(new Attempt(output, Department.submit(floor, output, null, denied ? 6 : 0), denied));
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
        var job = Department.submit(floor, faulty, null, 0);
        var ex = assertThrows(ExecutionException.class, () -> job.get(15, TimeUnit.SECONDS));
        assertInstanceOf(IOException.class, ex.getCause());
        assertEquals("Out of ink", ex.getCause().getMessage());
    }
}
