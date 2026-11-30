package software.ulpgc.presence.domain.model.attendance;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.ClockEventOfAnotherEmployeeException;
import software.ulpgc.presence.domain.exceptions.ClockEventOutOfOrderException;
import software.ulpgc.presence.domain.exceptions.DuplicateClockInException;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceTimelineTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");

    private static LocalDateTime monday(int hour, int minute) {
        return LocalDateTime.of(2026, 11, 23, hour, minute);
    }

    private static ClockEvent clockIn(LocalDateTime at) {
        return ClockEvent.clockIn(OFFICE_WORKER, at, ClockEventOrigin.ATTENDANCE_APP);
    }

    private static ClockEvent clockOut(LocalDateTime at) {
        return ClockEvent.clockOut(OFFICE_WORKER, at, ClockEventOrigin.ATTENDANCE_APP);
    }

    @Test
    void emptyTimelineIsNotClockedInAndHasNoWorkedIntervals() {
        AttendanceTimeline timeline = AttendanceTimeline.empty(OFFICE_WORKER);
        assertFalse(timeline.isClockedIn());
        assertEquals(List.of(), timeline.workedIntervals());
    }

    @Test
    void eachClockInWithItsClockOutIsAWorkedInterval() {
        AttendanceTimeline timeline = new AttendanceTimeline(OFFICE_WORKER, List.of(
                clockIn(monday(8, 0)), clockOut(monday(11, 0)), clockIn(monday(11, 30)), clockOut(monday(15, 0))));
        assertEquals(List.of(
                new TimeInterval(monday(8, 0), monday(11, 0)),
                new TimeInterval(monday(11, 30), monday(15, 0))), timeline.workedIntervals());
        assertFalse(timeline.isClockedIn());
    }

    @Test
    void lastClockInWithoutClockOutIsStillOpen() {
        AttendanceTimeline timeline = new AttendanceTimeline(OFFICE_WORKER, List.of(
                clockIn(monday(8, 0)), clockOut(monday(11, 0)), clockIn(monday(11, 30))));
        assertTrue(timeline.isClockedIn());
        assertEquals(Optional.of(monday(11, 30)), timeline.openClockIn());
        assertEquals(List.of(new TimeInterval(monday(8, 0), monday(11, 0))), timeline.workedIntervals());
    }

    @Test
    void appendingReturnsANewTimelineAndKeepsTheOriginal() {
        AttendanceTimeline empty = AttendanceTimeline.empty(OFFICE_WORKER);
        AttendanceTimeline clockedIn = empty.append(clockIn(monday(8, 0)));
        assertFalse(empty.isClockedIn());
        assertTrue(clockedIn.isClockedIn());
    }

    @Test
    void appendingASecondClockInIsRejected() {
        AttendanceTimeline clockedIn = AttendanceTimeline.empty(OFFICE_WORKER).append(clockIn(monday(8, 0)));
        assertThrows(DuplicateClockInException.class, () -> clockedIn.append(clockIn(monday(8, 1))));
    }

    @Test
    void eventsOfAnotherEmployeeAreRejected() {
        ClockEvent waiterClockIn = ClockEvent.clockIn(WAITER, monday(12, 0), ClockEventOrigin.ATTENDANCE_APP);
        assertThrows(ClockEventOfAnotherEmployeeException.class,
                () -> new AttendanceTimeline(OFFICE_WORKER, List.of(waiterClockIn)));
    }

    @Test
    void eventsMustBeInChronologicalOrder() {
        assertThrows(ClockEventOutOfOrderException.class,
                () -> new AttendanceTimeline(OFFICE_WORKER, List.of(clockIn(monday(8, 0)), clockOut(monday(7, 0)))));
    }
}
