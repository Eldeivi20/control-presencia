package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.JustificationForm;
import software.ulpgc.presence.admin.view.JustificationsDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

public class JustifyIncidentsCommand implements Command {
    private final AdministrationGateway gateway;
    private final JustificationForm form;
    private final JustificationsDisplay justificationsDisplay;
    private final SuccessDisplay successDisplay;
    private final FeedbackDisplay feedback;

    public JustifyIncidentsCommand(AdministrationGateway gateway, JustificationForm form, JustificationsDisplay justificationsDisplay,
                                   SuccessDisplay successDisplay, FeedbackDisplay feedback) {
        this.gateway = gateway;
        this.form = form;
        this.justificationsDisplay = justificationsDisplay;
        this.successDisplay = successDisplay;
        this.feedback = feedback;
    }

    @Override
    public void execute() {
        form.selectedEmployeeId().ifPresentOrElse(this::justifyIncidentsOf, () -> feedback.showProblem(SpanishTexts.NO_EMPLOYEE_SELECTED));
    }

    private void justifyIncidentsOf(String employeeId) {
        DateRange period = form.selectedPeriod();
        Justification justified = gateway.justifyIncidents(
                new Justification(employeeId, period.from(), period.to(), form.selectedIncidentType().orElse(null), form.reason()));
        justificationsDisplay.showJustifications(gateway.justificationsOf(employeeId));
        successDisplay.showSuccess(AdministrationTexts.justifiedIncidentsOf(justified));
    }
}
