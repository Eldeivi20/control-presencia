package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.exceptions.ClockEventOutOfOrderException;
import software.ulpgc.presence.domain.exceptions.ClockOutWithoutClockInException;
import software.ulpgc.presence.domain.exceptions.DuplicateClockInException;

import java.util.Optional;

public final class ClockingRules {
    private ClockingRules() {
    }

    public static void requireCanFollow(Optional<ClockEvent> lastEvent, ClockEvent nextEvent) {
        Optional<ClockEvent> openClockIn = lastEvent.filter(ClockEvent::isClockIn);
        if (nextEvent.isClockIn() && openClockIn.isPresent())
            throw new DuplicateClockInException(nextEvent.employeeId(), openClockIn.get().occurredAt());
        if (nextEvent.isClockOut() && openClockIn.isEmpty())
            throw new ClockOutWithoutClockInException(nextEvent.employeeId());
        lastEvent.ifPresent(last -> requireLaterThan(last, nextEvent));
    }

    private static void requireLaterThan(ClockEvent lastEvent, ClockEvent nextEvent) {
        if (!nextEvent.occurredAt().isAfter(lastEvent.occurredAt()))
            throw new ClockEventOutOfOrderException(lastEvent.occurredAt(), nextEvent.occurredAt());
    }
}
