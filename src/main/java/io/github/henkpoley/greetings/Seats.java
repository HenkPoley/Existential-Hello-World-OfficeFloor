package io.github.henkpoley.greetings;

import java.util.List;

import io.github.henkpoley.greetings.Paperwork.Hearing;
import io.github.henkpoley.greetings.Paperwork.Member;

/** Each seat has its own type, so OfficeFloor can give each its own Team. */
public final class Seats {
    static final List<Class<? extends Seat>> ALL = List.of(
            Chair.class, Secretary.class, Treasurer.class, Delegate.class, AgendaSeeker.class);

    abstract static class Seat {
        private final Member member;

        Seat(Member member) { this.member = member; }

        final void vote(Hearing hearing) { hearing.vote(member); }
    }

    public static final class Chair extends Seat { public Chair() { super(Member.CHAIR); } }
    public static final class Secretary extends Seat { public Secretary() { super(Member.SECRETARY); } }
    public static final class Treasurer extends Seat { public Treasurer() { super(Member.TREASURER); } }
    public static final class Delegate extends Seat { public Delegate() { super(Member.DELEGATE); } }
    public static final class AgendaSeeker extends Seat {
        public AgendaSeeker() { super(Member.STILL_LOOKING_FOR_THE_AGENDA); }
    }

    private Seats() { }
}
