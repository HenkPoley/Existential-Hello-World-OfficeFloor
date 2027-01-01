package io.github.henkpoley.greetings;

import java.util.EnumMap;
import java.util.Map;

import io.github.henkpoley.greetings.Paperwork.Application;
import net.officefloor.activity.team.build.TeamEmployer;
import net.officefloor.compile.spi.officefloor.ExternalServiceInput;
import net.officefloor.compile.spi.officefloor.OfficeFloorDeployer;
import net.officefloor.compile.spi.officefloor.source.OfficeFloorSourceContext;
import net.officefloor.compile.spi.officefloor.source.RequiredProperties;
import net.officefloor.compile.spi.officefloor.source.impl.AbstractOfficeFloorSource;
import net.officefloor.frame.api.function.FlowCallback;
import net.officefloor.frame.api.manage.FunctionManager;
import net.officefloor.frame.api.manage.InvalidParameterTypeException;
import net.officefloor.frame.api.manage.OfficeFloor;

/** Thirteen regional offices with their own committees, and one national office. Nobody is redundant. */
final class FloorPlan extends AbstractOfficeFloorSource implements Regions {
    private final Map<Bureau, String> firstSteps = new EnumMap<>(Bureau.class);
    private final Map<Bureau, FunctionManager> regions = new EnumMap<>(Bureau.class);
    private ExternalServiceInput<Request, Envelope> national;

    /** Finds all thirteen front desks at once. A missing one stops the opening, not the first greeting. */
    void open(OfficeFloor floor) throws Exception {
        for (Bureau bureau : Bureau.values()) {
            regions.put(bureau, floor.getOffice(bureau.office).getFunctionManager(firstSteps.get(bureau)));
        }
    }

    @Override
    public void submit(Application application, FlowCallback decided) throws InvalidParameterTypeException {
        regions.get(application.bureau()).invokeProcess(application, decided);
    }

    void submit(Request request, FlowCallback decided) {
        national.service(new Envelope(request), decided);
    }

    @Override
    protected void loadSpecification(SpecificationContext context) { }

    @Override
    public void specifyConfigurationProperties(RequiredProperties properties, OfficeFloorSourceContext context) { }

    @Override
    public void sourceOfficeFloor(OfficeFloorDeployer floor, OfficeFloorSourceContext context) throws Exception {
        for (Bureau bureau : Bureau.values()) {
            var office = floor.addDeployedOffice(bureau.office,
                    new RegionalCharter(step -> firstSteps.put(bureau, step)), null);
            var teams = TeamEmployer.employTeamDeployer(floor, context, office);
            for (var seat : Seats.ALL) {
                // Nobody sits on two committees.
                var team = teams.addTeam(seat.getSimpleName() + " of " + bureau.office,
                        "department/team.yml", context.createPropertyList());
                floor.link(office.getDeployedOfficeTeam(seat.getSimpleName()), team);
            }
        }
        floor.addDeployedOffice(Department.NATIONAL, new NationalCharter(input -> national = input), null);
    }
}
