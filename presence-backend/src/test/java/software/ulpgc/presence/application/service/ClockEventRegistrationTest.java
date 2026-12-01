package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.domain.exceptions.ClockEventInTheFutureException;
import software.ulpgc.presence.domain.exceptions.ClockOutWithoutClockInException;
import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.DuplicateClockInException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NURSE;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.domain.model.attendance.ClockEventType.CLOCK_IN;
import static software.ulpgc.presence.domain.model.attendance.ClockEventType.CLOCK_OUT;

class ClockEventRegistrationTest {
    private static final LocalDateTime MONDAY_AT_7_58 = LocalDateTime.of(2026, 11, 23, 7, 58);

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(MONDAY_AT_7_58);
    private final RegisterClockEventService registerClockEvent =
            new RegisterClockEventService(system.personnelFiles, system.clockEvents, system.timeProvider);

    private ClockEvent clockNow(EmployeeId employeeId, ClockEventType type) {
        return registerClockEvent.register(ClockEventRequest.atCurrentTime(employeeId, type, ClockEventOrigin.ATTENDANCE_APP));
    }

    @Test
    void clockInIsStoredWithTheCurrentTimeAndItsOrigin() {
        ClockEvent clockIn = clockNow(OFFICE_WORKER, CLOCK_IN);
        assertEquals(MONDAY_AT_7_58, clockIn.occurredAt());
        assertEquals(ClockEventOrigin.ATTENDANCE_APP, clockIn.origin());
        assertEquals(List.of(clockIn), system.clockEvents.eventsOf(OFFICE_WORKER));
    }

    @Test
    void clockOutAfterAClockInIsStored() {
        clockNow(OFFICE_WORKER, CLOCK_IN);
        system.moveTimeTo(MONDAY_AT_7_58.plusHours(7));
        clockNow(OFFICE_WORKER, CLOCK_OUT);
        assertEquals(2, system.clockEvents.eventsOf(OFFICE_WORKER).size());
    }

    @Test
    void unknownEmployeeCannotClockIn() {
        assertThrows(EmployeeNotFoundException.class, () -> clockNow(new EmployeeId("EMP-999"), CLOCK_IN));
    }

    @Test
    void secondClockInIsADuplicateAndIsNotStored() {
        clockNow(OFFICE_WORKER, CLOCK_IN);
        system.moveTimeTo(MONDAY_AT_7_58.plusMinutes(1));
        assertThrows(DuplicateClockInException.class, () -> clockNow(OFFICE_WORKER, CLOCK_IN));
        assertEquals(1, system.clockEvents.size());
    }

    @Test
    void clockOutWithoutAPreviousClockInIsRejected() {
        assertThrows(ClockOutWithoutClockInException.class, () -> clockNow(OFFICE_WORKER, CLOCK_OUT));
    }

    @Test
    void employeeWithoutAnyScheduleCannotClockIn() {
        assertThrows(ScheduleNotAssignedException.class, () -> clockNow(NEWCOMER, CLOCK_IN));
    }

    @Test
    void clockInOutsideTheAssignmentPeriodIsRejected() {
        system.moveTimeTo(LocalDateTime.of(2026, 12, 1, 8, 0));
        assertThrows(DateOutsideAssignmentPeriodException.class, () -> clockNow(OFFICE_WORKER, CLOCK_IN));
    }

    @Test
    void nightShiftStartedInsideThePeriodCanBeClosedAfterIt() {
        system.moveTimeTo(LocalDateTime.of(2026, 11, 30, 22, 55));
        clockNow(NURSE, CLOCK_IN);
        system.moveTimeTo(LocalDateTime.of(2026, 12, 1, 7, 2));
        assertDoesNotThrow(() -> clockNow(NURSE, CLOCK_OUT));
    }

    @Test
    void forgottenClockOutCanBeRegisteredLaterAsACorrection() {
        clockNow(OFFICE_WORKER, CLOCK_IN);
        system.moveTimeTo(LocalDateTime.of(2026, 11, 24, 7, 55));
        ClockEvent correction = registerClockEvent.register(ClockEventRequest.atTime(
                LocalDateTime.of(2026, 11, 23, 15, 0), OFFICE_WORKER, CLOCK_OUT, ClockEventOrigin.MANUAL_CORRECTION));
        assertEquals(ClockEventOrigin.MANUAL_CORRECTION, correction.origin());
        assertDoesNotThrow(() -> clockNow(OFFICE_WORKER, CLOCK_IN));
    }

    @Test
    void clockEventInTheFutureIsRejected() {
        assertThrows(ClockEventInTheFutureException.class, () -> registerClockEvent.register(ClockEventRequest.atTime(
                MONDAY_AT_7_58.plusHours(1), OFFICE_WORKER, CLOCK_IN, ClockEventOrigin.HTTP_API)));
    }
}
