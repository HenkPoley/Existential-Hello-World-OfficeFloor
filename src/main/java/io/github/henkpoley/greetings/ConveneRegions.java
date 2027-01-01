package io.github.henkpoley.greetings;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.henkpoley.greetings.Paperwork.Application;
import net.officefloor.frame.api.escalate.AsynchronousFlowTimedOutEscalation;
import net.officefloor.frame.api.function.AsynchronousFlow;
import net.officefloor.frame.api.function.FlowCallback;

public class ConveneRegions {
    public void convene(Request request, AsynchronousFlow allReplied) throws AsynchronousFlowTimedOutEscalation {
        var replies = request.replies();
        int attempt = replies.startAttempt();
        // After a restart, only the offices without a decision are convened again.
        var open = replies.undecided();
        var waiting = new AtomicInteger(open.size());
        if (open.isEmpty()) allReplied.complete(() -> { });
        for (Bureau bureau : open) {
            var application = new Application(bureau, request.vetoOffice() == bureau.number(),
                    permit -> replies.grant(bureau, permit));
            var answered = new AtomicBoolean();
            FlowCallback decided = failure -> {
                if (answered.getAndSet(true)) return;
                if (failure != null) replies.fail(bureau, attempt, failure);
                // One wait for all offices, so there is only one timeout to handle.
                if (waiting.decrementAndGet() == 0) allReplied.complete(() -> { });
            };
            submit(request.regions(), application, decided);
        }
    }

    /** An application that never arrives is a failure of that office, like any other. */
    private static void submit(Regions regions, Application application, FlowCallback decided) {
        try {
            regions.submit(application, decided);
        } catch (Exception undelivered) {
            try {
                decided.run(undelivered);
            } catch (Throwable ex) {
                throw new IllegalStateException("Could not record a failed application", ex);
            }
        }
    }
}
