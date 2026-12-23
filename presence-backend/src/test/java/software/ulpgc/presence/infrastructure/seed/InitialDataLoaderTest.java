package software.ulpgc.presence.infrastructure.seed;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.application.audit.AuditAction;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.infrastructure.seed.InitialData.DOCTOR;
import static software.ulpgc.presence.infrastructure.seed.InitialData.NEWCOMER;
import static software.ulpgc.presence.infrastructure.seed.InitialData.NURSE;
import static software.ulpgc.presence.infrastructure.seed.InitialData.OFFICE_WORKER;
import static software.ulpgc.presence.infrastructure.seed.InitialData.WAITER;

class InitialDataLoaderTest {
    private static final LocalDateTime WEDNESDAY_AT_10 = LocalDateTime.of(2026, 11, 25, 10, 0);
    private static final LocalDate TODAY = WEDNESDAY_AT_10.toLocalDate();
    private static final DateRange LAST_TWO_WEEKS = new DateRange(TODAY.minusDays(14), TODAY.minusDays(1));

    @TempDir
    Path temporaryFolder;

    private PresenceUseCases system;

    @BeforeEach
    void wireTheUseCasesOverAnEmptyDatabase() {
        system = PresenceUseCases.wiredOverSqlite(temporaryFolder.resolve("presence.db"), () -> WEDNESDAY_AT_10, PunctualityTolerance.ofMinutes(5));
    }

    @Test
    void emptyDatabaseReceivesTheTestEmployeesTheFourScheduleTypesAndTheirAssignments() {
        assertTrue(system.initialDataLoader().loadIfEmpty());
        List<String> employeeIds = system.listEmployees().listEmployees().stream().map(employee -> employee.id().value()).toList();
        assertEquals(List.of("EMP-001", "EMP-002", "EMP-003", "EMP-004", "EMP-005"), employeeIds);
        assertEquals(4, system.listSchedules().listSchedules().size());
        assertEquals(1, system.listAssignments().assignmentsOf(OFFICE_WORKER).size());
        assertEquals(List.of(), system.listAssignments().assignmentsOf(NEWCOMER));
    }

    @Test
    void databaseThatAlreadyHasDataIsLeftUntouched() {
        system.initialDataLoader().loadIfEmpty();
        List<ClockEvent> clockingsAfterTheFirstLoad = system.queryClockEvents().clockEventsOf(OFFICE_WORKER, LAST_TWO_WEEKS);
        assertFalse(system.initialDataLoader().loadIfEmpty());
        assertEquals(clockingsAfterTheFirstLoad, system.queryClockEvents().clockEventsOf(OFFICE_WORKER, LAST_TWO_WEEKS));
    }

    @Test
    void recentOfficeClockingsIncludeAnAbsenceAnEarlyDepartureAndALateArrival() {
        system.initialDataLoader().loadIfEmpty();
        List<Incident> officeIncidents = system.queryIncidents().incidentsIn(LAST_TWO_WEEKS, Optional.empty()).stream()
                .filter(incident -> incident.employeeId().equals(OFFICE_WORKER))
                .toList();
        assertEquals(List.of(
                new Incident(OFFICE_WORKER, TODAY.minusDays(8), IncidentType.ABSENCE, Duration.ofHours(7)).justifiedBecause("Cita médica"),
                new Incident(OFFICE_WORKER, TODAY.minusDays(5), IncidentType.EARLY_DEPARTURE, Duration.ofMinutes(45)),
                new Incident(OFFICE_WORKER, TODAY.minusDays(2), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(18))), officeIncidents);
    }

    @Test
    void initialClockingsAreMarkedAsInitialDataAndEveryChangeIsAudited() {
        system.initialDataLoader().loadIfEmpty();
        assertTrue(system.queryClockEvents().clockEventsOf(OFFICE_WORKER, LAST_TWO_WEEKS).stream()
                .allMatch(event -> event.origin() == ClockEventOrigin.INITIAL_DATA));
        long registeredEmployees = system.queryAuditTrail().entriesIn(DateRange.singleDay(TODAY)).stream()
                .filter(entry -> entry.action() == AuditAction.EMPLOYEE_REGISTERED)
                .count();
        assertEquals(5, registeredEmployees);
    }

    @Test
    void assignmentsCoverTheLastFourWeeksAndTheNextSixMonths() {
        system.initialDataLoader().loadIfEmpty();
        DateRange assignedPeriod = new DateRange(TODAY.minusDays(28), TODAY.plusDays(180));
        Stream.of(OFFICE_WORKER, WAITER, NURSE, DOCTOR).forEach(employee ->
                assertDoesNotThrow(() -> system.queryAttendance().attendanceOf(employee, assignedPeriod)));
    }

    @Test
    void holidaysOfThisYearAndTheNextAreDeclaredForEveryWorkCenterOrForTheHeadOffice() {
        system.initialDataLoader().loadIfEmpty();
        List<Holiday> holidays = system.listHolidays().listHolidays();
        assertEquals(22, holidays.size());
        assertTrue(holidays.contains(Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Natividad del Señor")));
        assertTrue(holidays.contains(Holiday.forEveryWorkCenter(LocalDate.of(2027, 5, 30), "Día de Canarias")));
        assertTrue(holidays.contains(Holiday.forWorkCenter(LocalDate.of(2027, 6, 24), "Fiesta local", "Oficina central")));
    }

    @Test
    void demoAbsenceOfTheOfficeWorkerAndEveryIncidentOfTheWaiterOnTheDayOfTheEarlyDepartureAreJustified() {
        system.initialDataLoader().loadIfEmpty();
        assertEquals(List.of(Justification.ofIncidentType(OFFICE_WORKER, DateRange.singleDay(TODAY.minusDays(8)), IncidentType.ABSENCE, "Cita médica")),
                system.listJustifications().justificationsOf(OFFICE_WORKER));
        assertEquals(List.of(Justification.ofEveryIncident(WAITER, DateRange.singleDay(TODAY.minusDays(5)), "Asuntos propios")),
                system.listJustifications().justificationsOf(WAITER));
    }

    @Test
    void demoJustificationsCoverIncidentsThatReallyHappened() {
        system.initialDataLoader().loadIfEmpty();
        List<Incident> justifiedIncidents = system.queryIncidents().incidentsIn(LAST_TWO_WEEKS, Optional.empty()).stream()
                .filter(Incident::isJustified)
                .toList();
        assertEquals(List.of(
                new Incident(OFFICE_WORKER, TODAY.minusDays(8), IncidentType.ABSENCE, Duration.ofHours(7)).justifiedBecause("Cita médica"),
                new Incident(WAITER, TODAY.minusDays(5), IncidentType.EARLY_DEPARTURE, Duration.ofMinutes(45)).justifiedBecause("Asuntos propios")),
                justifiedIncidents);
    }

    @Test
    void demoClockingsLeaveTheHolidaysOfWeeklySchedulesUntouched() {
        LocalDate immaculateConception = LocalDate.of(2026, 12, 8);
        PresenceUseCases startedTheDayAfter = PresenceUseCases.wiredOverSqlite(
                temporaryFolder.resolve("december.db"), () -> LocalDateTime.of(2026, 12, 9, 10, 0), PunctualityTolerance.ofMinutes(5));
        startedTheDayAfter.initialDataLoader().loadIfEmpty();
        assertEquals(List.of(), startedTheDayAfter.queryClockEvents().clockEventsOf(OFFICE_WORKER, DateRange.singleDay(immaculateConception)));
        List<Optional<DailyStatus>> officeWorkerAndWaiter = startedTheDayAfter.queryDailyOverview().overviewOn(immaculateConception).stream()
                .limit(2)
                .map(entry -> entry.attendance().map(DailyAttendance::status))
                .toList();
        assertEquals(List.of(Optional.of(DailyStatus.HOLIDAY), Optional.of(DailyStatus.HOLIDAY)), officeWorkerAndWaiter);
    }

    @Test
    void employeeWithoutScheduleIsLoadedWithoutClockings() {
        system.initialDataLoader().loadIfEmpty();
        assertEquals(List.of(), system.queryClockEvents().clockEventsOf(NEWCOMER, LAST_TWO_WEEKS));
    }
}
