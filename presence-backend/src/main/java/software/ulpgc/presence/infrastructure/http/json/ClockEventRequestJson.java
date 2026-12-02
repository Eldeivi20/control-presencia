package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.util.Optional;

public record ClockEventRequestJson(String type, String origin, String occurredAt) {
    public ClockEventRequest toRequestOf(EmployeeId employeeId) {
        ClockEventType eventType = HttpValues.enumValue(ClockEventType.class, type, "type");
        ClockEventOrigin eventOrigin = Optional.ofNullable(origin)
                .map(value -> HttpValues.enumValue(ClockEventOrigin.class, value, "origin"))
                .orElse(ClockEventOrigin.HTTP_API);
        return Optional.ofNullable(occurredAt)
                .map(value -> ClockEventRequest.atTime(HttpValues.dateTime(value, "occurredAt"), employeeId, eventType, eventOrigin))
                .orElseGet(() -> ClockEventRequest.atCurrentTime(employeeId, eventType, eventOrigin));
    }
}
