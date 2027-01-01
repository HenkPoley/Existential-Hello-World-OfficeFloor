package io.github.henkpoley.greetings;

import java.util.function.Consumer;

import net.officefloor.activity.compose.ComposeConfiguration;
import net.officefloor.activity.compose.build.ComposeEmployer;
import net.officefloor.activity.govern.build.GovernanceEmployer;
import net.officefloor.activity.managedobject.build.ManagedObjectEmployer;
import net.officefloor.compile.spi.office.OfficeArchitect;
import net.officefloor.compile.spi.office.source.OfficeSourceContext;
import net.officefloor.compile.spi.office.source.impl.AbstractOfficeSource;
import net.officefloor.compile.spi.officefloor.ExternalServiceInput;

/** The national office owns the archive and its independent audit. */
final class NationalCharter extends AbstractOfficeSource {
    private final Consumer<ExternalServiceInput<Request, Envelope>> frontDesk;

    NationalCharter(Consumer<ExternalServiceInput<Request, Envelope>> frontDesk) { this.frontDesk = frontDesk; }

    @Override
    protected void loadSpecification(SpecificationContext context) { }

    @Override
    public void sourceOffice(OfficeArchitect office, OfficeSourceContext context) throws Exception {
        office.enableAutoWireObjects();
        var properties = context.createPropertyList();
        var composer = ComposeEmployer.employComposeArchitect(office, context);
        ManagedObjectEmployer.employManagedObjectArchitect(office, composer, context)
                .addManagedObject("archive", "department/archive.yml", properties);
        composer.addGovernance("audit", GovernanceEmployer.employGovernanceArchitect(office, composer, context)
                .addGovernance("audit", "department/audit.yml", properties));
        frontDesk.accept(composer.addComposition("procedure",
                start -> {
                    Procedure.requireEnding(start.getConfiguration(), PublishGreeting.class);
                    return start.getStartFunction().addExternalServiceInput(Request.class, Envelope.class);
                },
                "department/national.yml", properties, ComposeConfiguration.class));
    }
}
