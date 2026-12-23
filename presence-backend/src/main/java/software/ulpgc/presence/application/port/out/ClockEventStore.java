package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.List;

public interface ClockEventStore {
    void append(ClockEvent event);

    List<ClockEvent> eventsOf(EmployeeId employeeId);
}
