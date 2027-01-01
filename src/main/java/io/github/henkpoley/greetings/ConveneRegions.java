package io.github.henkpoley.greetings;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.henkpoley.greetings.Paperwork.Application;
import net.officefloor.frame.api.escalate.AsynchronousFlowTimedOutEscalation;
import net.officefloor.frame.api.function.AsynchronousFlow;

public class ConveneRegions {
    public void convene(Request request, AsynchronousFlow allReplied)
            throws Exception, AsynchronousFlowTimedOutEscalation {
        request.attempts().incrementAndGet();
        var replies = request.replies();
        // After a restart, only the offices without a permit are convened again.
        var open = Arrays.stream(Bureau.values()).filter(b -> !replies.permits().containsKey(b)).toList();
        var waiting = new AtomicInteger(open.size());
        if (open.isEmpty()) allReplied.complete(() -> { });
        for (Bureau bureau : open) {
            var application = new Application(bureau, request.vetoOffice() == bureau.number(),
                    permit -> replies.permits().put(bureau, permit));
            request.regions().submit(application, failure -> {
                if (failure != null) replies.failures().put(bureau, failure);
                // One wait for all offices, so there is only one timeout to handle.
                if (waiting.decrementAndGet() == 0) allReplied.complete(() -> { });
            });
        }
    }
}
