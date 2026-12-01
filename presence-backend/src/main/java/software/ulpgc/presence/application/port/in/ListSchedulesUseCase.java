package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.schedule.Schedule;

import java.util.List;

public interface ListSchedulesUseCase {
    List<Schedule> listSchedules();
}
