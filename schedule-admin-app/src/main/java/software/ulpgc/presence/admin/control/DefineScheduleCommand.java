package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.ScheduleForm;
import software.ulpgc.presence.admin.view.SchedulesDisplay;
import software.ulpgc.presence.admin.view.UnreadableScheduleException;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

import java.util.Optional;

public class DefineScheduleCommand implements Command {
    private final AdministrationGateway gateway;
    private final ScheduleForm form;
    private final SchedulesDisplay schedulesDisplay;
    private final SuccessDisplay successDisplay;
    private final FeedbackDisplay feedback;

    public DefineScheduleCommand(AdministrationGateway gateway, ScheduleForm form, SchedulesDisplay schedulesDisplay,
                                 SuccessDisplay successDisplay, FeedbackDisplay feedback) {
        this.gateway = gateway;
        this.form = form;
        this.schedulesDisplay = schedulesDisplay;
        this.successDisplay = successDisplay;
        this.feedback = feedback;
    }

    @Override
    public void execute() {
        scheduleInTheForm().ifPresent(this::define);
    }

    private Optional<Schedule> scheduleInTheForm() {
        try {
            return Optional.of(form.scheduleDraft().toSchedule());
        } catch (UnreadableScheduleException exception) {
            feedback.showProblem(exception.getMessage());
            return Optional.empty();
        }
    }

    private void define(Schedule schedule) {
        Schedule defined = gateway.defineSchedule(schedule);
        schedulesDisplay.showSchedules(gateway.schedules());
        successDisplay.showSuccess(AdministrationTexts.definedScheduleOf(defined));
    }
}
