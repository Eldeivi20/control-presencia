package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record ClockEventJson(String id, String employeeId, String occurredAt, String type, String origin) {
    public static ClockEventJson from(ClockEvent event) {
        return new ClockEventJson(
                event.id().toString(),
                event.employeeId().value(),
                HttpValues.text(event.occurredAt()),
                event.type().name(),
                event.origin().name());
    }
}
