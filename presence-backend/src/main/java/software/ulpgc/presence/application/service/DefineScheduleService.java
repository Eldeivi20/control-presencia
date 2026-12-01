package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.exceptions.ScheduleAlreadyExistsException;
import software.ulpgc.presence.application.port.in.DefineScheduleUseCase;
import software.ulpgc.presence.application.port.out.ScheduleRepository;
import software.ulpgc.presence.domain.model.schedule.Schedule;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class DefineScheduleService implements DefineScheduleUseCase {
    private final ScheduleRepository schedules;

    public DefineScheduleService(ScheduleRepository schedules) {
        this.schedules = requirePresent(schedules, "schedule repository");
    }

    @Override
    public Schedule define(Schedule schedule) {
        requirePresent(schedule, "schedule to define");
        if (schedules.findById(schedule.id()).isPresent()) throw new ScheduleAlreadyExistsException(schedule.id());
        schedules.save(schedule);
        return schedule;
    }
}
