package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.ClockEvent;

public interface RegisterClockEventUseCase {
    ClockEvent register(ClockEventRequest request);
}
