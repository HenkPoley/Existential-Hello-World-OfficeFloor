package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Application;
import net.officefloor.frame.api.function.FlowCallback;

/** Where the national office sends its applications. */
@FunctionalInterface
interface Regions {
    void submit(Application application, FlowCallback decided) throws Exception;
}
