package io.github.henkpoley.greetings;

import java.util.HashSet;

import net.officefloor.activity.compose.ComposeConfiguration;

/** Reads a procedure before the building opens. OfficeFloor accepts one that stops halfway. */
final class Procedure {
    /** Follows every "next" from the first step. The last step must be the given one. */
    static void requireEnding(ComposeConfiguration procedure, Class<?> ending) {
        var visited = new HashSet<String>();
        String step = procedure.getStart();
        while (visited.add(step)) {
            var function = procedure.getFunctions().get(step);
            if (function == null) throw new IllegalStateException("The procedure has no step \"" + step + "\"");
            if (function.getNext() == null) {
                if (ending.getName().equals(function.getClassName())) return;
                throw new IllegalStateException("The procedure stops at \"" + step
                        + "\" and never reaches " + ending.getSimpleName());
            }
            step = function.getNext();
        }
        throw new IllegalStateException("The procedure goes round in circles at \"" + step + "\"");
    }

    private Procedure() { }
}
