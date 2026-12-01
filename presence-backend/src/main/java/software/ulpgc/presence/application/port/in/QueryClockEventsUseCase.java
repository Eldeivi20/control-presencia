package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.List;

public interface QueryClockEventsUseCase {
    List<ClockEvent> clockEventsOf(EmployeeId employeeId, DateRange period);
}
