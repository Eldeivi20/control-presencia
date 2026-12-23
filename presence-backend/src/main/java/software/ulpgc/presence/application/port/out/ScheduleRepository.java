package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;

import java.util.List;
import java.util.Optional;

public interface ScheduleRepository {
    void save(Schedule schedule);

    Optional<Schedule> findById(ScheduleId scheduleId);

    List<Schedule> findAll();
}
