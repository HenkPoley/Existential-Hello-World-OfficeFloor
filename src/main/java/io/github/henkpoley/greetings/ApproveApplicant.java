package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Recognised;
import io.github.henkpoley.greetings.Paperwork.Approved;
import net.officefloor.plugin.section.clazz.Parameter;

public class ApproveApplicant {
    public Approved approve(@Parameter Recognised applicant) {
        return applicant.approve();
    }
}
