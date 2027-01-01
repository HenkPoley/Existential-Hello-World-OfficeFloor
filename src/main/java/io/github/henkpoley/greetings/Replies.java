package io.github.henkpoley.greetings;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.henkpoley.greetings.Paperwork.Permit;

/**
 * What the regions sent back. They may reply at the same time.
 * The first decision of an office is final. A crash is not a decision, and counts only in its own attempt.
 */
final class Replies {
    private sealed interface Decision { }
    private record Granted(Permit permit) implements Decision { }
    private record Refused(MotionRejectedException rejection) implements Decision { }

    private final Map<Bureau, Decision> decisions = new EnumMap<>(Bureau.class);
    private final Map<Bureau, Throwable> crashes = new EnumMap<>(Bureau.class);
    private int attempt;

    /** Forgets the crashes of the previous attempt, but never a decision. */
    synchronized int startAttempt() {
        crashes.clear();
        return ++attempt;
    }

    synchronized int attempts() { return attempt; }

    synchronized List<Bureau> undecided() {
        return Arrays.stream(Bureau.values()).filter(bureau -> !decisions.containsKey(bureau)).toList();
    }

    synchronized void grant(Bureau bureau, Permit permit) {
        decisions.putIfAbsent(bureau, new Granted(permit));
    }

    synchronized void fail(Bureau bureau, int duringAttempt, Throwable failure) {
        if (failure instanceof MotionRejectedException rejection) {
            decisions.putIfAbsent(bureau, new Refused(rejection));
        } else if (duringAttempt == attempt) {
            crashes.put(bureau, failure);
        }
    }

    /** One veto settles the whole greeting, whatever happened in the other offices. */
    synchronized void requireNoVeto() throws MotionRejectedException {
        for (Bureau bureau : Bureau.IN_GREETING_ORDER) {
            if (decisions.get(bureau) instanceof Refused refusal) throw refusal.rejection();
        }
    }

    synchronized Permit permitFrom(Bureau bureau) throws MotionRejectedException, RegionFailedException {
        Decision decision = decisions.get(bureau);
        if (decision instanceof Granted granted) return granted.permit();
        if (decision instanceof Refused refusal) throw refusal.rejection();
        Throwable crash = crashes.get(bureau);
        if (crash != null) throw new RegionFailedException(bureau, crash);
        throw new IllegalStateException(bureau.office + " lost its printing permit");
    }
}
