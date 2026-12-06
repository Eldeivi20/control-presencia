package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.client.AttendanceGateway;

public class LoadEmployeesCommand implements Command {
    private final AttendanceGateway gateway;
    private final AttendanceDisplay display;

    public LoadEmployeesCommand(AttendanceGateway gateway, AttendanceDisplay display) {
        this.gateway = gateway;
        this.display = display;
    }

    @Override
    public void execute() {
        display.showEmployees(gateway.employees());
    }
}
