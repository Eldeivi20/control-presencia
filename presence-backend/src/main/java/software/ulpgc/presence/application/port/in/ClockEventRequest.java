package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDateTime;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record ClockEventRequest(EmployeeId employeeId, ClockEventType type, ClockEventOrigin origin, Optional<LocalDateTime> occurredAt) {
    public ClockEventRequest {
        employeeId = requirePresent(employeeId, "clocking employee id");
        type = requirePresent(type, "clock event type");
        origin = requirePresent(origin, "clock event origin");
        occurredAt = requirePresent(occurredAt, "clock event date and time");
    }

    public static ClockEventRequest atCurrentTime(EmployeeId employeeId, ClockEventType type, ClockEventOrigin origin) {
        return new ClockEventRequest(employeeId, type, origin, Optional.empty());
    }

    public static ClockEventRequest atTime(LocalDateTime occurredAt, EmployeeId employeeId, ClockEventType type, ClockEventOrigin origin) {
        return new ClockEventRequest(employeeId, type, origin, Optional.of(requirePresent(occurredAt, "clock event date and time")));
    }
}
