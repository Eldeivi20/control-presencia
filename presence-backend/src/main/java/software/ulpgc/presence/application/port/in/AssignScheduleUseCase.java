package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

public interface AssignScheduleUseCase {
    ScheduleAssignment assign(ScheduleAssignment assignment);
}
