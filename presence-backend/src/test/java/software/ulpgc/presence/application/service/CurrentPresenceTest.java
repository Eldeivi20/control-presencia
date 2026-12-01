package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.application.port.in.CurrentPresence;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NURSE;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;

class CurrentPresenceTest {
    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(november(23, 10, 0));
    private final GetCurrentPresenceService currentPresence =
            new GetCurrentPresenceService(system.personnelFiles, system.evaluator, system.timeProvider);

    private static LocalDateTime november(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 11, day, hour, minute);
    }

    @Test
    void clockedInEmployeeIsPresentSinceTheClockIn() {
        system.recordClockings(OFFICE_WORKER, november(23, 7, 58));
        CurrentPresence presence = currentPresence.currentPresenceOf(OFFICE_WORKER);
        assertTrue(presence.isClockedIn());
        assertEquals(Optional.of(november(23, 7, 58)), presence.clockedInSince());
        assertEquals(DailyStatus.PRESENT, presence.currentWorkday().orElseThrow().status());
    }

    @Test
    void employeeWhoHasNotClockedInShowsTheStatusOfToday() {
        CurrentPresence presence = currentPresence.currentPresenceOf(OFFICE_WORKER);
        assertFalse(presence.isClockedIn());
        assertEquals(DailyStatus.ABSENT, presence.currentWorkday().orElseThrow().status());
    }

    @Test
    void nightShiftAfterMidnightStillBelongsToTheWorkdayItStarted() {
        system.moveTimeTo(november(7, 2, 0));
        system.recordClockings(NURSE, november(6, 22, 55));
        DailyAttendance currentWorkday = currentPresence.currentPresenceOf(NURSE).currentWorkday().orElseThrow();
        assertEquals(LocalDate.of(2026, 11, 6), currentWorkday.date());
        assertEquals(DailyStatus.PRESENT, currentWorkday.status());
    }

    @Test
    void employeeWithoutScheduleTodayHasNoCurrentWorkday() {
        assertEquals(Optional.empty(), currentPresence.currentPresenceOf(NEWCOMER).currentWorkday());
    }

    @Test
    void unknownEmployeeHasNoPresence() {
        assertThrows(EmployeeNotFoundException.class, () -> currentPresence.currentPresenceOf(new EmployeeId("EMP-999")));
    }
}
