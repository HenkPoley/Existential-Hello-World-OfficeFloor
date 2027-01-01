package io.github.henkpoley.greetings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import io.github.henkpoley.greetings.Paperwork.Permit;

/** What the regions sent back. They may reply at the same time. */
record Replies(Map<Bureau, Permit> permits, Map<Bureau, Throwable> failures) {
    Replies() {
        this(Collections.synchronizedMap(new EnumMap<>(Bureau.class)),
                Collections.synchronizedMap(new EnumMap<>(Bureau.class)));
    }

    Permit permitFrom(Bureau bureau) throws MotionRejectedException, RegionFailedException {
        // A permit settles the matter, even if an abandoned attempt fails later.
        Permit permit = permits.get(bureau);
        if (permit != null) return permit;
        Throwable failure = failures.get(bureau);
        if (failure instanceof MotionRejectedException rejection) throw rejection;
        if (failure != null) throw new RegionFailedException(bureau, failure);
        throw new IllegalStateException(bureau.office + " lost its printing permit");
    }
}
