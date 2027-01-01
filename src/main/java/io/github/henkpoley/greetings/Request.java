package io.github.henkpoley.greetings;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** One greeting. OfficeFloor injects it into any national step that asks for it. */
record Request(Regions regions, OutputStream output, PrintStream minutes, int vetoOffice,
               Replies replies, AtomicInteger attempts, AtomicReference<Exception> outcome) {
    Request(Regions regions, OutputStream output, PrintStream minutes, int vetoOffice) {
        this(regions, output, minutes, vetoOffice, new Replies(), new AtomicInteger(), new AtomicReference<>());
    }
}
