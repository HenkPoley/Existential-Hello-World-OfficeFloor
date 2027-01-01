package io.github.henkpoley.greetings;

import net.officefloor.plugin.clazz.FlowInterface;
import net.officefloor.plugin.section.clazz.Parameter;

/** One for one: restarts only the offices without a decision, and gives up after three attempts. */
public class Supervisor {
    static final int MAX_ATTEMPTS = 3;

    @FlowInterface
    interface Strategy { void restart(); }

    public void supervise(@Parameter Throwable failure, Request request, Strategy strategy)
            throws MotionRejectedException {
        // A veto is a decision. There is nothing left to restart.
        request.replies().requireNoVeto();
        if (request.replies().attempts() < MAX_ATTEMPTS) {
            strategy.restart();
            return;
        }
        request.outcome().set(new IllegalStateException(
                "The supervisor gave up after " + MAX_ATTEMPTS + " attempts. " + failure, failure));
    }
}
