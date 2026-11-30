package software.ulpgc.presence.domain.exceptions;

import java.time.LocalDateTime;

public class ClockEventOutOfOrderException extends InvalidClockEventException {
    public ClockEventOutOfOrderException(LocalDateTime lastEventAt, LocalDateTime attemptedAt) {
        super("A clock event at " + attemptedAt + " must be later than the last one at " + lastEventAt);
    }
}
