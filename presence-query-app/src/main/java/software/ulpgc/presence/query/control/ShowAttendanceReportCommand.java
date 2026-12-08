package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.query.view.AttendanceReportDisplay;

public class ShowAttendanceReportCommand implements Command {
    private final QueryGateway gateway;
    private final EmployeeSelection employeeSelection;
    private final PeriodSelection periodSelection;
    private final AttendanceReportDisplay display;
    private final FeedbackDisplay feedback;

    public ShowAttendanceReportCommand(QueryGateway gateway, EmployeeSelection employeeSelection, PeriodSelection periodSelection,
                                       AttendanceReportDisplay display, FeedbackDisplay feedback) {
        this.gateway = gateway;
        this.employeeSelection = employeeSelection;
        this.periodSelection = periodSelection;
        this.display = display;
        this.feedback = feedback;
    }

    @Override
    public void execute() {
        employeeSelection.selectedEmployeeId().ifPresentOrElse(this::showReportOf, () -> feedback.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED));
    }

    private void showReportOf(String employeeId) {
        DateRange period = periodSelection.selectedPeriod();
        display.showAttendanceReport(gateway.attendanceOf(employeeId, period.from(), period.to()));
    }
}
