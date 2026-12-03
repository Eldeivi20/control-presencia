package software.ulpgc.presence.client.http;

import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;

import java.time.LocalDateTime;

record ClockEventPayload(ClockEventType type, ClockEventOrigin origin, LocalDateTime occurredAt) {
}
