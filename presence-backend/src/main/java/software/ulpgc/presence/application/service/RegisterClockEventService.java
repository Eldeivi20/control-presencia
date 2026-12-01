package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.application.port.in.RegisterClockEventUseCase;
import software.ulpgc.presence.application.port.out.ClockEventStore;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockingRules;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.LocalDateTime;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class RegisterClockEventService implements RegisterClockEventUseCase {
    private final PersonnelFiles personnelFiles;
    private final ClockEventStore clockEvents;
    private final TimeProvider timeProvider;

    public RegisterClockEventService(PersonnelFiles personnelFiles, ClockEventStore clockEvents, TimeProvider timeProvider) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.clockEvents = requirePresent(clockEvents, "clock event store");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public ClockEvent register(ClockEventRequest request) {
        requirePresent(request, "clock event request");
        personnelFiles.requireEmployee(request.employeeId());
        LocalDateTime now = timeProvider.now();
        ClockEvent event = ClockEvent.of(request.employeeId(), request.occurredAt().orElse(now), request.type(), request.origin());
        ClockingRules.requireNotInTheFuture(event, now);
        requireScheduleForClockIn(event);
        personnelFiles.timelineOf(event.employeeId()).append(event);
        clockEvents.append(event);
        return event;
    }

    private void requireScheduleForClockIn(ClockEvent event) {
        if (!event.isClockIn()) return;
        personnelFiles.planOf(event.employeeId()).requireCoverageOf(DateRange.singleDay(event.occurredAt().toLocalDate()));
    }
}
