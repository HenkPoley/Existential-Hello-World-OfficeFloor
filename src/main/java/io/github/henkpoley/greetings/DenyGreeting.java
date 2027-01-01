package io.github.henkpoley.greetings;

import net.officefloor.plugin.section.clazz.Parameter;

public class DenyGreeting {
    public void deny(@Parameter MotionRejectedException rejection, Request request) {
        request.outcome().set(rejection);
    }
}
