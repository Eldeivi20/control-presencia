package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.QueryClockEventsUseCase;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class QueryClockEventsService implements QueryClockEventsUseCase {
    private final PersonnelFiles personnelFiles;

    public QueryClockEventsService(PersonnelFiles personnelFiles) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
    }

    @Override
    public List<ClockEvent> clockEventsOf(EmployeeId employeeId, DateRange period) {
        requirePresent(period, "queried period");
        personnelFiles.requireEmployee(employeeId);
        return personnelFiles.timelineOf(employeeId).events().stream()
                .filter(event -> period.contains(event.occurredAt().toLocalDate()))
                .toList();
    }
}
