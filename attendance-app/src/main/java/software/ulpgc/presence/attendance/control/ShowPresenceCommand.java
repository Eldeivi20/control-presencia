package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;

public class ShowPresenceCommand implements Command {
    private final AttendanceGateway gateway;
    private final EmployeeSelection selection;
    private final AttendanceDisplay display;

    public ShowPresenceCommand(AttendanceGateway gateway, EmployeeSelection selection, AttendanceDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
    }

    @Override
    public void execute() {
        selection.selectedEmployeeId().ifPresent(employeeId -> display.showPresence(gateway.currentPresenceOf(employeeId)));
    }
}
