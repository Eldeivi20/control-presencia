package software.ulpgc.presence.application.exceptions;

import software.ulpgc.presence.domain.model.schedule.ScheduleId;

public class ScheduleAlreadyExistsException extends AlreadyExistsException {
    public ScheduleAlreadyExistsException(ScheduleId scheduleId) {
        super("Schedule " + scheduleId + " is already defined");
    }
}
