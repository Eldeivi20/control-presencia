package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.attendance.view.Correction;
import software.ulpgc.presence.attendance.view.CorrectionForm;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.SpanishTexts;

public class RegisterCorrectionCommand implements Command {
    private final AttendanceGateway gateway;
    private final EmployeeSelection selection;
    private final CorrectionForm form;
    private final AttendanceDisplay display;

    public RegisterCorrectionCommand(AttendanceGateway gateway, EmployeeSelection selection, CorrectionForm form, AttendanceDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.form = form;
        this.display = display;
    }

    @Override
    public void execute() {
        selection.selectedEmployeeId().ifPresentOrElse(
                employeeId -> form.askForCorrection().ifPresent(correction -> register(employeeId, correction)),
                () -> display.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED));
    }

    private void register(String employeeId, Correction correction) {
        ClockEvent event = gateway.clockAt(employeeId, correction.type(), ClockEventOrigin.MANUAL_CORRECTION, correction.occurredAt());
        display.showSuccess(SpanishTexts.registeredClockEventOf(event) + " como corrección");
        display.showPresence(gateway.currentPresenceOf(employeeId));
    }
}
