package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.SpanishTexts;

public class ClockCommand implements Command {
    private final AttendanceGateway gateway;
    private final EmployeeSelection selection;
    private final AttendanceDisplay display;
    private final ClockEventType type;

    public ClockCommand(AttendanceGateway gateway, EmployeeSelection selection, AttendanceDisplay display, ClockEventType type) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
        this.type = type;
    }

    @Override
    public void execute() {
        selection.selectedEmployeeId().ifPresentOrElse(this::clock, () -> display.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED));
    }

    private void clock(String employeeId) {
        ClockEvent event = gateway.clock(employeeId, type, ClockEventOrigin.ATTENDANCE_APP);
        display.showSuccess(SpanishTexts.registeredClockEventOf(event));
        display.showPresence(gateway.currentPresenceOf(employeeId));
    }
}
