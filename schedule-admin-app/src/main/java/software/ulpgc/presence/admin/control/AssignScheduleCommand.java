package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.AssignmentForm;
import software.ulpgc.presence.admin.view.AssignmentsDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

import java.util.Optional;

public class AssignScheduleCommand implements Command {
    private final AdministrationGateway gateway;
    private final AssignmentForm form;
    private final AssignmentsDisplay assignmentsDisplay;
    private final SuccessDisplay successDisplay;
    private final FeedbackDisplay feedback;

    public AssignScheduleCommand(AdministrationGateway gateway, AssignmentForm form, AssignmentsDisplay assignmentsDisplay,
                                 SuccessDisplay successDisplay, FeedbackDisplay feedback) {
        this.gateway = gateway;
        this.form = form;
        this.assignmentsDisplay = assignmentsDisplay;
        this.successDisplay = successDisplay;
        this.feedback = feedback;
    }

    @Override
    public void execute() {
        Optional<String> employeeId = form.selectedEmployeeId();
        Optional<String> scheduleId = form.selectedScheduleId();
        if (employeeId.isEmpty()) feedback.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED);
        else if (scheduleId.isEmpty()) feedback.showProblem(AdministrationTexts.NO_SCHEDULE_SELECTED);
        else assign(employeeId.get(), scheduleId.get(), form.selectedPeriod());
    }

    private void assign(String employeeId, String scheduleId, DateRange period) {
        Assignment assignment = gateway.assignSchedule(employeeId, scheduleId, period.from(), period.to());
        assignmentsDisplay.showAssignments(gateway.assignmentsOf(employeeId), gateway.schedules());
        successDisplay.showSuccess(AdministrationTexts.assignedScheduleOf(assignment));
    }
}
