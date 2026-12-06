package software.ulpgc.presence.attendance.view;

import software.ulpgc.presence.client.model.ClockEventType;

import java.time.LocalDateTime;

public record Correction(ClockEventType type, LocalDateTime occurredAt) {
}
