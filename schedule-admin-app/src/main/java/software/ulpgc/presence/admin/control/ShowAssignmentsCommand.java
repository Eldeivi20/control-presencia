package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AssignmentsDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;

public class ShowAssignmentsCommand implements Command {
    private final AdministrationGateway gateway;
    private final EmployeeSelection selection;
    private final AssignmentsDisplay display;

    public ShowAssignmentsCommand(AdministrationGateway gateway, EmployeeSelection selection, AssignmentsDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
    }

    @Override
    public void execute() {
        selection.selectedEmployeeId().ifPresent(this::showAssignmentsOf);
    }

    private void showAssignmentsOf(String employeeId) {
        display.showAssignments(gateway.assignmentsOf(employeeId), gateway.schedules());
    }
}
