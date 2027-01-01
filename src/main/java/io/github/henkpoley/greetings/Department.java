package io.github.henkpoley.greetings;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import io.github.henkpoley.greetings.Paperwork.Member;
import net.officefloor.frame.api.OfficeFrame;
import net.officefloor.frame.api.build.ManagedFunctionBuilder;
import net.officefloor.frame.api.build.None;
import net.officefloor.frame.api.build.OfficeBuilder;
import net.officefloor.frame.api.build.OfficeFloorBuilder;
import net.officefloor.frame.api.function.FlowCallback;
import net.officefloor.frame.api.function.ManagedFunction;
import net.officefloor.frame.api.manage.OfficeFloor;
import net.officefloor.frame.impl.spi.team.ExecutorFixedTeamSource;

/** The wiring diagram. OfficeFloor schedules the hearings, joins the votes and enforces the audit. */
final class Department {
    static final String NATIONAL = "Office of Actually Doing the Thing";
    private static final String ARCHIVE = "National Greeting Archive";
    private static final String AUDIT = "Independent Audit";
    private static final String START = "Prepare paperwork";
    private static final String CALL = "Convene regional offices";
    private static final String FILE = "File printing permits";
    private static final String PRINT = "Publish greeting";

    private enum Input { APPLICATION }
    private enum Desk { REQUEST, ARCHIVE }

    static OfficeFloor build() throws Exception {
        OfficeFloorBuilder floor = OfficeFrame.createOfficeFloorBuilder();
        // Five one-seat Teams are shared across all hearings.
        for (Member member : Member.values()) {
            floor.addTeam(member.name(), ExecutorFixedTeamSource.class).setTeamSize(1);
        }
        for (Bureau bureau : Bureau.values()) {
            charter(floor.addOffice(bureau.office));
        }
        nationalOffice(floor);
        return floor.buildOfficeFloor();
    }

    private static void charter(OfficeBuilder office) {
        step(office, START, "Grant provisional existence", Paperwork::prepare);
        step(office, "Grant provisional existence", "Hold hearing", Paperwork::grantProvisionalExistence);

        ManagedFunctionBuilder<Input, Member> hearing = office.addManagedFunction("Hold hearing", () -> context -> {
            Paperwork application = (Paperwork) context.getObject(Input.APPLICATION);
            for (Member member : Member.values()) {
                // A callback makes the next function wait for every ballot.
                context.doFlow(member, application, FlowCallback.ESCALATE);
            }
            context.setNextFunctionArgument(application);
        });
        hearing.linkParameter(Input.APPLICATION, Paperwork.class);
        hearing.setNextFunction("Recognise existence", Paperwork.class);
        for (Member member : Member.values()) {
            String name = "Ballot of " + member.name();
            office.registerTeam(member.name(), member.name());
            var ballot = step(office, name, null, application -> application.vote(member));
            ballot.setResponsibleTeam(member.name());
            hearing.linkFlow(member, name, Paperwork.class, true);
        }
        step(office, "Recognise existence", "Approve existence", Paperwork::recognise);
        step(office, "Approve existence", "Authorise typography", Paperwork::approve);
        step(office, "Authorise typography", "Issue permit", Paperwork::authorise);
        step(office, "Issue permit", null, Paperwork::issuePermit);
    }

    private static ManagedFunctionBuilder<Input, None> step(OfficeBuilder office, String name,
                                                            String next, Consumer<Paperwork> work) {
        ManagedFunctionBuilder<Input, None> function = office.addManagedFunction(name, () -> context -> {
            Paperwork application = (Paperwork) context.getObject(Input.APPLICATION);
            work.accept(application);
            if (next != null) context.setNextFunctionArgument(application);
        });
        function.linkParameter(Input.APPLICATION, Paperwork.class);
        if (next != null) function.setNextFunction(next, Paperwork.class);
        return function;
    }

    private static void nationalOffice(OfficeFloorBuilder floor) {
        OfficeBuilder office = floor.addOffice(NATIONAL);
        office.setDefaultAsynchronousFlowTimeout(20_000);
        floor.addManagedObject(ARCHIVE, new ArchiveAudit.Source()).setManagingOffice(NATIONAL);
        office.registerManagedObjectSource(ARCHIVE, ARCHIVE);
        office.addProcessManagedObject(ARCHIVE, ARCHIVE).mapGovernance(AUDIT);
        office.addGovernance(AUDIT, NationalArchive.class, ArchiveAudit::new);

        ManagedFunctionBuilder<Desk, None> call = office.addManagedFunction(CALL, () -> context -> {
            Request request = (Request) context.getObject(Desk.REQUEST);
            for (Bureau bureau : Bureau.values()) {
                var function = request.floor.getOffice(bureau.office).getFunctionManager(START);
                var pending = context.createAsynchronousFlow();
                function.invokeProcess(request.applications.get(bureau), failure ->
                        pending.complete(() -> {
                            if (failure != null) request.failures.put(bureau, failure);
                        }));
            }
            context.setNextFunctionArgument(request);
        });
        call.linkParameter(Desk.REQUEST, Request.class);
        call.setNextFunction(FILE, Request.class);

        var filing = archiveFunction(office, FILE, context -> {
            Request request = (Request) context.getObject(Desk.REQUEST);
            NationalArchive archive = (NationalArchive) context.getObject(Desk.ARCHIVE);
            // All regional processes have finished. File permits in greeting order.
            for (Bureau bureau : Bureau.IN_GREETING_ORDER) {
                Throwable failure = request.failures.get(bureau);
                if (failure != null) throw failure;
            }
            for (Bureau bureau : Bureau.IN_GREETING_ORDER) {
                archive.file(request.applications.get(bureau).permit());
            }
            context.setNextFunctionArgument(request);
        });
        filing.addGovernance(AUDIT);
        filing.setNextFunction(PRINT, Request.class);

        // Leaving the governed step triggers ArchiveAudit before this function can run.
        archiveFunction(office, PRINT, context -> {
            Request request = (Request) context.getObject(Desk.REQUEST);
            NationalArchive archive = (NationalArchive) context.getObject(Desk.ARCHIVE);
            archive.publish(request.output, request.minutes);
        });
    }

    private static ManagedFunctionBuilder<Desk, None> archiveFunction(
            OfficeBuilder office, String name, ManagedFunction<Desk, None> action) {
        var function = office.addManagedFunction(name, () -> action);
        function.linkParameter(Desk.REQUEST, Request.class);
        function.linkManagedObject(Desk.ARCHIVE, ARCHIVE, NationalArchive.class);
        return function;
    }

    private static final class Request {
        final OfficeFloor floor;
        final OutputStream output;
        final PrintStream minutes;
        final Map<Bureau, Paperwork> applications = new EnumMap<>(Bureau.class);
        // Regional offices may reply at the same time.
        final Map<Bureau, Throwable> failures = Collections.synchronizedMap(new EnumMap<>(Bureau.class));

        Request(OfficeFloor floor, OutputStream output, PrintStream minutes, int vetoOffice) {
            this.floor = floor;
            this.output = output;
            this.minutes = minutes;
            for (Bureau bureau : Bureau.values()) {
                applications.put(bureau, new Paperwork(bureau, vetoOffice == bureau.number()));
            }
        }
    }

    static CompletableFuture<Void> submit(OfficeFloor floor, OutputStream output,
                                          PrintStream minutes, int vetoOffice) throws Exception {
        var done = new CompletableFuture<Void>();
        var request = new Request(floor, output, minutes, vetoOffice);
        floor.getOffice(NATIONAL).getFunctionManager(CALL).invokeProcess(request, failure -> {
            if (failure == null) done.complete(null);
            else done.completeExceptionally(failure);
        });
        return done;
    }

    private Department() { }
}
