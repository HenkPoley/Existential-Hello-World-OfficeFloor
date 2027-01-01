package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Hearing;
import net.officefloor.plugin.section.clazz.Parameter;

public class Ballots {
    public void chair(@Parameter Hearing hearing, Seats.Chair seat) { seat.vote(hearing); }
    public void secretary(@Parameter Hearing hearing, Seats.Secretary seat) { seat.vote(hearing); }
    public void treasurer(@Parameter Hearing hearing, Seats.Treasurer seat) { seat.vote(hearing); }
    public void delegate(@Parameter Hearing hearing, Seats.Delegate seat) { seat.vote(hearing); }
    public void agendaSeeker(@Parameter Hearing hearing, Seats.AgendaSeeker seat) { seat.vote(hearing); }
}
