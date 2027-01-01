package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Hearing;
import io.github.henkpoley.greetings.Paperwork.Provisional;
import net.officefloor.plugin.clazz.FlowInterface;
import net.officefloor.plugin.clazz.FlowSuccessful;
import net.officefloor.plugin.section.clazz.Parameter;
import net.officefloor.plugin.section.clazz.Spawn;

public class HoldHearing {
    /** Without @Spawn the committee would vote one member at a time. */
    @FlowInterface
    interface Ballots {
        @Spawn void chair(Hearing hearing, FlowSuccessful counted);
        @Spawn void secretary(Hearing hearing, FlowSuccessful counted);
        @Spawn void treasurer(Hearing hearing, FlowSuccessful counted);
        @Spawn void delegate(Hearing hearing, FlowSuccessful counted);
        @Spawn void agendaSeeker(Hearing hearing, FlowSuccessful counted);
    }

    public Hearing hold(@Parameter Provisional applicant, Ballots ballots) {
        Hearing hearing = applicant.convene();
        // The callbacks make the next step wait for every ballot.
        FlowSuccessful counted = () -> { };
        ballots.chair(hearing, counted);
        ballots.secretary(hearing, counted);
        ballots.treasurer(hearing, counted);
        ballots.delegate(hearing, counted);
        ballots.agendaSeeker(hearing, counted);
        return hearing;
    }
}
