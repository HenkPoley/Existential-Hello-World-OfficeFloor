package io.github.henkpoley.greetings;

import net.officefloor.frame.api.build.None;
import net.officefloor.frame.api.governance.Governance;
import net.officefloor.frame.api.governance.GovernanceContext;
import net.officefloor.frame.api.managedobject.ManagedObject;
import net.officefloor.frame.api.managedobject.source.impl.AbstractManagedObjectSource;

/** OfficeFloor calls enforceGovernance on leaving the governed filing step. */
final class ArchiveAudit implements Governance<NationalArchive, None> {
    private NationalArchive archive;

    @Override
    public void governManagedObject(NationalArchive archive, GovernanceContext<None> context) {
        this.archive = archive;
    }

    @Override
    public void enforceGovernance(GovernanceContext<None> context) {
        archive.audit();
    }

    @Override
    public void disregardGovernance(GovernanceContext<None> context) {
        if (archive != null) archive.discard();
    }

    static final class Source extends AbstractManagedObjectSource<None, None> {
        @Override
        protected void loadSpecification(SpecificationContext context) { }

        @Override
        protected void loadMetaData(MetaDataContext<None, None> context) {
            context.setObjectClass(NationalArchive.class);
            context.addManagedObjectExtension(NationalArchive.class,
                    object -> (NationalArchive) object.getObject());
        }

        @Override
        protected ManagedObject getManagedObject() {
            NationalArchive archive = new NationalArchive();
            return () -> archive;
        }
    }
}
