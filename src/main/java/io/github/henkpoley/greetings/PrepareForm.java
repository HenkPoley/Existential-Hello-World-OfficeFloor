package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Application;
import io.github.henkpoley.greetings.Paperwork.Form;
import net.officefloor.plugin.section.clazz.Parameter;

public class PrepareForm {
    public Form prepare(@Parameter Application application) {
        return application.prepare();
    }
}
