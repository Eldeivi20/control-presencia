package software.ulpgc.presence.client;

import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.CurrentPresence;

import java.time.LocalDateTime;

public interface AttendanceGateway extends PresenceGateway {
    ClockEvent clock(String employeeId, ClockEventType type, ClockEventOrigin origin);

    ClockEvent clockAt(String employeeId, ClockEventType type, ClockEventOrigin origin, LocalDateTime occurredAt);

    CurrentPresence currentPresenceOf(String employeeId);
}
