package software.ulpgc.presence.domain.model.attendance;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.ClockEventInTheFutureException;
import software.ulpgc.presence.domain.exceptions.ClockEventOutOfOrderException;
import software.ulpgc.presence.domain.exceptions.ClockOutWithoutClockInException;
import software.ulpgc.presence.domain.exceptions.DuplicateClockInException;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClockingRulesTest {
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final LocalDateTime NOON = LocalDateTime.of(2026, 11, 24, 12, 0);

    private static ClockEvent clockIn(LocalDateTime at) {
        return ClockEvent.clockIn(WAITER, at, ClockEventOrigin.ATTENDANCE_APP);
    }

    private static ClockEvent clockOut(LocalDateTime at) {
        return ClockEvent.clockOut(WAITER, at, ClockEventOrigin.ATTENDANCE_APP);
    }

    @Test
    void firstClockInIsAllowed() {
        assertDoesNotThrow(() -> ClockingRules.requireCanFollow(Optional.empty(), clockIn(NOON)));
    }

    @Test
    void clockOutAfterAClockInIsAllowed() {
        assertDoesNotThrow(() -> ClockingRules.requireCanFollow(Optional.of(clockIn(NOON)), clockOut(NOON.plusHours(4))));
    }

    @Test
    void clockInAfterAClockOutIsAllowed() {
        assertDoesNotThrow(() -> ClockingRules.requireCanFollow(Optional.of(clockOut(NOON)), clockIn(NOON.plusHours(4))));
    }

    @Test
    void clockOutWithoutAnyPreviousEventIsRejected() {
        assertThrows(ClockOutWithoutClockInException.class,
                () -> ClockingRules.requireCanFollow(Optional.empty(), clockOut(NOON)));
    }

    @Test
    void secondClockOutInARowHasNoClockInToClose() {
        assertThrows(ClockOutWithoutClockInException.class,
                () -> ClockingRules.requireCanFollow(Optional.of(clockOut(NOON)), clockOut(NOON.plusHours(1))));
    }

    @Test
    void secondClockInInARowIsADuplicate() {
        assertThrows(DuplicateClockInException.class,
                () -> ClockingRules.requireCanFollow(Optional.of(clockIn(NOON)), clockIn(NOON.plusMinutes(1))));
    }

    @Test
    void clockInRepeatedAtTheSameInstantIsADuplicate() {
        assertThrows(DuplicateClockInException.class,
                () -> ClockingRules.requireCanFollow(Optional.of(clockIn(NOON)), clockIn(NOON)));
    }

    @Test
    void eventEarlierThanTheLastOneIsOutOfOrder() {
        assertThrows(ClockEventOutOfOrderException.class,
                () -> ClockingRules.requireCanFollow(Optional.of(clockIn(NOON)), clockOut(NOON.minusHours(1))));
    }

    @Test
    void eventAtTheCurrentTimeIsNotInTheFuture() {
        assertDoesNotThrow(() -> ClockingRules.requireNotInTheFuture(clockIn(NOON), NOON));
    }

    @Test
    void eventAfterTheCurrentTimeIsInTheFuture() {
        assertThrows(ClockEventInTheFutureException.class,
                () -> ClockingRules.requireNotInTheFuture(clockIn(NOON.plusMinutes(1)), NOON));
    }
}
