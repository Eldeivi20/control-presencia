package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ListSchedulesUseCase;
import software.ulpgc.presence.application.port.out.ScheduleRepository;
import software.ulpgc.presence.domain.model.schedule.Schedule;

import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class ListSchedulesService implements ListSchedulesUseCase {
    private final ScheduleRepository schedules;

    public ListSchedulesService(ScheduleRepository schedules) {
        this.schedules = requirePresent(schedules, "schedule repository");
    }

    @Override
    public List<Schedule> listSchedules() {
        return schedules.findAll().stream()
                .sorted(Comparator.comparing(schedule -> schedule.id().value()))
                .toList();
    }
}
