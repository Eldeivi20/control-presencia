package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.application.port.in.AttendanceReport;
import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NURSE;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.WAITER;

class PresenceQueriesTest {
    private static final DateRange MONDAY_AND_TUESDAY = new DateRange(november(23), november(24));

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(november(25, 10, 0));
    private final QueryAttendanceService attendance = new QueryAttendanceService(system.personnelFiles, system.evaluator, system.timeProvider);
    private final QueryClockEventsService clockEvents = new QueryClockEventsService(system.personnelFiles);
    private final QueryIncidentsService incidents = new QueryIncidentsService(system.personnelFiles, system.evaluator, system.timeProvider);
    private final QueryDailyOverviewService dailyOverview = new QueryDailyOverviewService(system.personnelFiles, system.evaluator, system.timeProvider);

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    private static LocalDateTime november(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 11, day, hour, minute);
    }

    @BeforeEach
    void recordMondayAndTuesdayClockings() {
        system.recordClockings(OFFICE_WORKER, november(23, 7, 58), november(23, 15, 0), november(24, 8, 20), november(24, 15, 0));
        system.recordClockings(WAITER, november(24, 11, 58), november(24, 16, 0), november(24, 20, 15), november(25, 0, 0));
    }

    @Test
    void attendanceReportGivesEveryDayAndTheTotalsOfThePeriod() {
        AttendanceReport report = attendance.attendanceOf(OFFICE_WORKER, MONDAY_AND_TUESDAY);
        assertEquals(List.of(DailyStatus.COMPLIANT, DailyStatus.WITH_INCIDENTS), report.days().stream().map(DailyAttendance::status).toList());
        assertEquals(Duration.ofHours(13).plusMinutes(42), report.workedDuration());
        assertEquals(Duration.ofHours(14), report.expectedDuration());
        assertEquals(Duration.ofMinutes(-18), report.deviation());
        assertEquals(List.of(new Incident(OFFICE_WORKER, november(24), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(20))), report.incidents());
    }

    @Test
    void attendanceReportOfAnEmployeeWithoutScheduleIsRejected() {
        assertThrows(ScheduleNotAssignedException.class, () -> attendance.attendanceOf(NEWCOMER, MONDAY_AND_TUESDAY));
    }

    @Test
    void attendanceReportBeyondTheAssignmentPeriodIsRejected() {
        DateRange endOfNovemberAndStartOfDecember = new DateRange(november(28), LocalDate.of(2026, 12, 2));
        assertThrows(DateOutsideAssignmentPeriodException.class, () -> attendance.attendanceOf(OFFICE_WORKER, endOfNovemberAndStartOfDecember));
    }

    @Test
    void attendanceReportOfAnUnknownEmployeeIsRejected() {
        assertThrows(EmployeeNotFoundException.class, () -> attendance.attendanceOf(new EmployeeId("EMP-999"), MONDAY_AND_TUESDAY));
    }

    @Test
    void clockEventsAreFilteredByThePeriod() {
        List<LocalDateTime> tuesdayClockings = clockEvents.clockEventsOf(OFFICE_WORKER, DateRange.singleDay(november(24))).stream()
                .map(ClockEvent::occurredAt)
                .toList();
        assertEquals(List.of(november(24, 8, 20), november(24, 15, 0)), tuesdayClockings);
    }

    @Test
    void incidentsOfEveryoneAreListedByDateAndEmployee() {
        assertEquals(List.of(
                new Incident(NURSE, november(23), IncidentType.ABSENCE, Duration.ofHours(8)),
                new Incident(OFFICE_WORKER, november(24), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(20)),
                new Incident(WAITER, november(24), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(15))),
                incidents.incidentsIn(MONDAY_AND_TUESDAY, Optional.empty()));
    }

    @Test
    void incidentsCanBeFilteredByType() {
        List<EmployeeId> lateEmployees = incidents.incidentsIn(MONDAY_AND_TUESDAY, Optional.of(IncidentType.LATE_ARRIVAL)).stream()
                .map(Incident::employeeId)
                .toList();
        assertEquals(List.of(OFFICE_WORKER, WAITER), lateEmployees);
    }

    @Test
    void dailyOverviewGivesTheStatusOfEveryEmployee() {
        List<Optional<DailyStatus>> tuesdayStatuses = dailyOverview.overviewOn(november(24)).stream()
                .map(entry -> entry.attendance().map(DailyAttendance::status))
                .toList();
        assertEquals(List.of(
                Optional.of(DailyStatus.WITH_INCIDENTS),
                Optional.of(DailyStatus.WITH_INCIDENTS),
                Optional.of(DailyStatus.REST_DAY),
                Optional.of(DailyStatus.REST_DAY),
                Optional.<DailyStatus>empty()), tuesdayStatuses);
    }
}
