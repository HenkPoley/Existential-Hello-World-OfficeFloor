package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Form;
import io.github.henkpoley.greetings.Paperwork.Provisional;
import net.officefloor.plugin.section.clazz.Parameter;

public class GrantExistence {
    public Provisional grant(@Parameter Form applicant) {
        return applicant.grantProvisionalExistence();
    }
}
