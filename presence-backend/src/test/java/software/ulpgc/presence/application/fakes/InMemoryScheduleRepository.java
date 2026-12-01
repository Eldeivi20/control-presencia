package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.ScheduleRepository;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryScheduleRepository implements ScheduleRepository {
    private final Map<ScheduleId, Schedule> schedulesById = new LinkedHashMap<>();

    @Override
    public void save(Schedule schedule) {
        schedulesById.put(schedule.id(), schedule);
    }

    @Override
    public Optional<Schedule> findById(ScheduleId scheduleId) {
        return Optional.ofNullable(schedulesById.get(scheduleId));
    }

    @Override
    public List<Schedule> findAll() {
        return List.copyOf(schedulesById.values());
    }
}
