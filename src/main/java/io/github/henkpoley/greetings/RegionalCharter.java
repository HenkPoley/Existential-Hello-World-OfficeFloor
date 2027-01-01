package io.github.henkpoley.greetings;

import java.util.function.Consumer;

import net.officefloor.activity.compose.ComposeConfiguration;
import net.officefloor.activity.compose.build.ComposeEmployer;
import net.officefloor.activity.managedobject.build.ManagedObjectEmployer;
import net.officefloor.compile.spi.office.OfficeArchitect;
import net.officefloor.compile.spi.office.source.OfficeSourceContext;
import net.officefloor.compile.spi.office.source.impl.AbstractOfficeSource;

/** Every regional office is chartered separately under the same regional.yml. */
final class RegionalCharter extends AbstractOfficeSource {
    private final Consumer<String> frontDesk;

    /** The front desk learns which function takes new applications. */
    RegionalCharter(Consumer<String> frontDesk) { this.frontDesk = frontDesk; }

    @Override
    protected void loadSpecification(SpecificationContext context) { }

    @Override
    public void sourceOffice(OfficeArchitect office, OfficeSourceContext context) throws Exception {
        office.enableAutoWireObjects();
        office.enableAutoWireTeams();
        var properties = context.createPropertyList();
        var composer = ComposeEmployer.employComposeArchitect(office, context);
        var objects = ManagedObjectEmployer.employManagedObjectArchitect(office, composer, context);
        for (var seat : Seats.ALL) {
            // A step that needs this seat runs on the Team of this seat.
            office.addOfficeTeam(seat.getSimpleName()).addTypeQualification(null, seat.getName());
            var seatProperties = context.createPropertyList();
            seatProperties.addProperty("seat").setValue(seat.getName());
            objects.addManagedObject(seat.getSimpleName(), "department/seat.yml", seatProperties);
        }
        composer.addComposition("procedure", start -> {
            Procedure.requireEnding(start.getConfiguration(), IssuePermit.class);
            start.getStartFunction().addExecutionExplorer(steps ->
                    frontDesk.accept(steps.getInitialManagedFunction().getManagedFunctionName()));
            return null;
        }, "department/regional.yml", properties, ComposeConfiguration.class);
    }
}
