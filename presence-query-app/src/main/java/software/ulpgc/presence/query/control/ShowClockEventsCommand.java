package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.query.view.ClockEventsDisplay;

public class ShowClockEventsCommand implements Command {
    private final QueryGateway gateway;
    private final EmployeeSelection employeeSelection;
    private final PeriodSelection periodSelection;
    private final ClockEventsDisplay display;
    private final FeedbackDisplay feedback;

    public ShowClockEventsCommand(QueryGateway gateway, EmployeeSelection employeeSelection, PeriodSelection periodSelection,
                                  ClockEventsDisplay display, FeedbackDisplay feedback) {
        this.gateway = gateway;
        this.employeeSelection = employeeSelection;
        this.periodSelection = periodSelection;
        this.display = display;
        this.feedback = feedback;
    }

    @Override
    public void execute() {
        employeeSelection.selectedEmployeeId().ifPresentOrElse(this::showClockEventsOf, () -> feedback.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED));
    }

    private void showClockEventsOf(String employeeId) {
        DateRange period = periodSelection.selectedPeriod();
        display.showClockEvents(gateway.clockEventsOf(employeeId, period.from(), period.to()));
    }
}
