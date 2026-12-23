package software.ulpgc.presence.client.contract;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Incident;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.client.model.IncidentType.ABSENCE;
import static software.ulpgc.presence.client.model.IncidentType.EARLY_DEPARTURE;
import static software.ulpgc.presence.client.model.IncidentType.LATE_ARRIVAL;

class QueryGatewayContractTest {
    private static final LocalDate WEDNESDAY = RunningBackend.WEDNESDAY_AT_10.toLocalDate();
    private static final LocalDate TWO_WEEKS_AGO = WEDNESDAY.minusDays(14);
    private static final LocalDate YESTERDAY = WEDNESDAY.minusDays(1);

    @TempDir
    Path temporaryFolder;

    private RunningBackend backend;
    private QueryGateway queries;

    @BeforeEach
    void startBackend() {
        backend = RunningBackend.withInitialDataIn(temporaryFolder);
        queries = backend.gateway();
    }

    @AfterEach
    void stopBackend() {
        backend.close();
    }

    @Test
    void attendanceReportGivesEveryDayAndTheTotalsOfThePeriod() {
        AttendanceReport report = queries.attendanceOf("EMP-001", TWO_WEEKS_AGO, YESTERDAY);
        assertEquals(14, report.days().size());
        assertEquals(4200, report.expectedMinutes());
        assertEquals(3757, report.workedMinutes());
        assertEquals(-443, report.deviationMinutes());
        assertEquals(DailyStatus.JUSTIFIED, report.days().get(6).status());
        assertEquals(List.of(ABSENCE, EARLY_DEPARTURE, LATE_ARRIVAL), report.incidents().stream().map(Incident::type).toList());
    }

    @Test
    void clockEventsOfADayComeInOrderWithTheirOrigin() {
        List<ClockEvent> yesterday = queries.clockEventsOf("EMP-001", YESTERDAY, YESTERDAY);
        assertEquals(List.of(YESTERDAY.atTime(7, 57), YESTERDAY.atTime(15, 2)), yesterday.stream().map(ClockEvent::occurredAt).toList());
        assertTrue(yesterday.stream().allMatch(event -> event.origin() == ClockEventOrigin.INITIAL_DATA));
    }

    @Test
    void incidentsCanBeFilteredByType() {
        List<Incident> lateArrivals = queries.incidentsIn(TWO_WEEKS_AGO, YESTERDAY, Optional.of(LATE_ARRIVAL));
        assertTrue(lateArrivals.stream().allMatch(incident -> incident.type() == LATE_ARRIVAL));
        assertTrue(lateArrivals.contains(new Incident("EMP-001", WEDNESDAY.minusDays(2), LATE_ARRIVAL, 18)));
    }

    @Test
    void justifiedIncidentCarriesTheReasonOfItsJustification() {
        LocalDate eightDaysAgo = WEDNESDAY.minusDays(8);
        List<Incident> absences = queries.incidentsIn(eightDaysAgo, eightDaysAgo, Optional.of(ABSENCE));
        assertTrue(absences.contains(new Incident("EMP-001", eightDaysAgo, ABSENCE, 420).justifiedBecause("Cita médica")));
    }

    @Test
    void holidayOfTheAttendanceReportCarriesItsName() {
        LocalDate immaculateConception = LocalDate.of(2026, 12, 8);
        DailyAttendance holiday = queries.attendanceOf("EMP-001", immaculateConception, immaculateConception).days().getFirst();
        assertEquals(DailyStatus.HOLIDAY, holiday.status());
        assertEquals(Optional.of("Inmaculada Concepción"), holiday.holidayName());
        assertEquals(0, holiday.expectedMinutes());
    }

    @Test
    void dailyOverviewIncludesTheEmployeeWithoutSchedule() {
        List<EmployeeDailyAttendance> overview = queries.dailyOverviewOn(YESTERDAY);
        assertEquals(5, overview.size());
        assertEquals(DailyStatus.COMPLIANT, overview.getFirst().workday().orElseThrow().status());
        assertFalse(overview.getLast().scheduleAssigned());
        assertEquals(Optional.empty(), overview.getLast().workday());
    }

    @Test
    void auditEntriesOfTheInitialDataAreListed() {
        assertEquals("EMPLOYEE_REGISTERED", queries.auditEntriesIn(WEDNESDAY, WEDNESDAY).getFirst().action());
    }

    @Test
    void reportBeyondTheAssignmentPeriodIsRejected() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> queries.attendanceOf("EMP-001", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)));
        assertEquals(422, rejection.status());
        assertEquals("DATE_OUTSIDE_ASSIGNMENT_PERIOD", rejection.errorCode());
    }
}
