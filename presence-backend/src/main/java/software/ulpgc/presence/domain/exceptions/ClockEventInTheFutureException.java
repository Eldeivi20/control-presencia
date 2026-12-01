package software.ulpgc.presence.domain.exceptions;

import java.time.LocalDateTime;

public class ClockEventInTheFutureException extends InvalidClockEventException {
    public ClockEventInTheFutureException(LocalDateTime attemptedAt, LocalDateTime now) {
        super("A clock event at " + attemptedAt + " cannot be registered before it happens, it is now " + now);
    }
}
