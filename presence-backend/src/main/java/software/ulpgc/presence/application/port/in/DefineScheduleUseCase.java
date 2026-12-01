package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.schedule.Schedule;

public interface DefineScheduleUseCase {
    Schedule define(Schedule schedule);
}
