package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Hearing;
import io.github.henkpoley.greetings.Paperwork.Recognised;
import net.officefloor.plugin.section.clazz.Parameter;

public class RecogniseApplicant {
    public Recognised recognise(@Parameter Hearing hearing) throws MotionRejectedException {
        return hearing.recognise();
    }
}
