package io.github.henkpoley.greetings;

import net.officefloor.frame.api.build.None;
import net.officefloor.frame.api.managedobject.ManagedObject;
import net.officefloor.frame.api.managedobject.source.impl.AbstractManagedObjectSource;

/** Public so that OfficeFloor can create it. The archive itself stays private. */
public final class ArchiveSource extends AbstractManagedObjectSource<None, None> {
    @Override
    protected void loadSpecification(SpecificationContext context) { }

    @Override
    protected void loadMetaData(MetaDataContext<None, None> context) {
        context.setObjectClass(NationalArchive.class);
        context.addManagedObjectExtension(NationalArchive.class, object -> (NationalArchive) object.getObject());
    }

    @Override
    protected ManagedObject getManagedObject() {
        NationalArchive archive = new NationalArchive();
        return () -> archive;
    }
}
