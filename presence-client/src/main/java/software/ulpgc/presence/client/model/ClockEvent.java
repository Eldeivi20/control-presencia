package software.ulpgc.presence.client.model;

import java.time.LocalDateTime;

public record ClockEvent(String id, String employeeId, LocalDateTime occurredAt, ClockEventType type, ClockEventOrigin origin) {
}
