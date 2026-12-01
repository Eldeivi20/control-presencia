package software.ulpgc.presence.application.exceptions;

import software.ulpgc.presence.domain.model.schedule.ScheduleId;

public class ScheduleNotFoundException extends NotFoundException {
    public ScheduleNotFoundException(ScheduleId scheduleId) {
        super("Schedule " + scheduleId + " does not exist");
    }
}
