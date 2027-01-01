package io.github.henkpoley.greetings;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.CompletableFuture;

import net.officefloor.compile.OfficeFloorCompiler;
import net.officefloor.compile.classes.OfficeFloorJavaCompiler;
import net.officefloor.frame.api.manage.OfficeFloor;

/** An open building with all its offices staffed. */
final class Department implements AutoCloseable {
    static final String NATIONAL = "Office of Actually Doing the Thing";

    private final FloorPlan plan = new FloorPlan();
    private final OfficeFloor floor;

    private Department() throws Exception {
        var compiler = OfficeFloorCompiler.newOfficeFloorCompiler(null);
        compiler.setOfficeFloorSource(plan);
        var compiled = new OfficeFloor[1];
        // Use proxies for the flow interfaces. Compiled ones would force our own types to be public.
        OfficeFloorJavaCompiler.runWithoutCompiler(() -> compiled[0] = compiler.compile("Department"));
        floor = compiled[0];
        floor.openOfficeFloor();
        try {
            plan.open(floor);
        } catch (Exception ex) {
            floor.close();
            throw ex;
        }
    }

    static Department open() throws Exception { return new Department(); }

    OfficeFloor floor() { return floor; }

    Regions regions() { return plan; }

    CompletableFuture<Void> submit(OutputStream output, PrintStream minutes, int vetoOffice) {
        return submit(new Request(plan, output, minutes, vetoOffice));
    }

    CompletableFuture<Void> submit(Request request) {
        var done = new CompletableFuture<Void>();
        plan.submit(request, failure -> {
            Throwable reason = failure != null ? failure : request.outcome().get();
            if (reason == null) done.complete(null);
            else done.completeExceptionally(reason);
        });
        return done;
    }

    @Override
    public void close() throws Exception { floor.close(); }
}
