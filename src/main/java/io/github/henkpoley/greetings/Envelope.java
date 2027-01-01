package io.github.henkpoley.greetings;

import net.officefloor.frame.api.managedobject.InputManagedObject;
import net.officefloor.frame.api.managedobject.recycle.CleanupEscalation;

/** Carries one object into an office, where OfficeFloor injects it by type. */
final class Envelope implements InputManagedObject {
    private final Object contents;

    Envelope(Object contents) { this.contents = contents; }

    @Override
    public Object getObject() { return contents; }

    @Override
    public void clean(CleanupEscalation[] escalations) { }
}
