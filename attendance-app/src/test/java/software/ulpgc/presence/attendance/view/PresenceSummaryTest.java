package software.ulpgc.presence.attendance.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Interval;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PresenceSummaryTest {
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);
    private static final LocalDateTime EIGHT_TWENTY = WEDNESDAY.atTime(8, 20);
    private static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");

    private static Interval hours(int startHour, int endHour) {
        LocalDateTime start = WEDNESDAY.atTime(startHour, 0);
        LocalDateTime end = endHour == 0 ? WEDNESDAY.plusDays(1).atStartOfDay() : WEDNESDAY.atTime(endHour, 0);
        return new Interval(start, end);
    }

    private static DailyAttendance workday(DailyStatus status, List<Interval> expected, LocalDateTime clockedInSince, List<Incident> incidents) {
        long expectedMinutes = expected.stream().mapToLong(interval -> Duration.between(interval.start(), interval.end()).toMinutes()).sum();
        return new DailyAttendance("EMP-001", WEDNESDAY, status, null, expected, List.of(), clockedInSince,
                expectedMinutes, 0, -expectedMinutes, incidents);
    }

    @Test
    void employeeInsideShowsSinceWhenAndHowTheWorkdayIsGoing() {
        DailyAttendance lateDay = workday(DailyStatus.PRESENT, List.of(hours(8, 15)), EIGHT_TWENTY,
                List.of(new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 20)));
        PresenceSummary summary = PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, true, EIGHT_TWENTY, lateDay));
        assertEquals("Dentro desde el 25/11/2026 a las 08:20", summary.headline());
        assertEquals("Jornada del 25/11/2026: Presente", summary.workday());
        assertEquals("Horario previsto: 08:00 a 15:00", summary.expectedHours());
        assertEquals("Trabajado: 0 min de 7 h 00 min (desviación -7 h 00 min)", summary.workedTime());
        assertEquals(List.of("Retraso de 20 min"), summary.incidents());
        assertEquals(Optional.of(DailyStatus.PRESENT), summary.status());
    }

    @Test
    void employeeOutsideIsShownAsOutside() {
        DailyAttendance notStarted = workday(DailyStatus.NOT_STARTED, List.of(hours(8, 15)), null, List.of());
        PresenceSummary summary = PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, notStarted));
        assertEquals("Fuera", summary.headline());
        assertFalse(summary.clockedIn());
    }

    @Test
    void splitWorkdayListsEverySlot() {
        DailyAttendance restaurantDay = workday(DailyStatus.NOT_STARTED, List.of(hours(12, 16), hours(20, 0)), null, List.of());
        assertEquals("Horario previsto: 12:00 a 16:00 y 20:00 a 00:00",
                PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, restaurantDay)).expectedHours());
    }

    @Test
    void restDayHasNoExpectedWork() {
        DailyAttendance restDay = workday(DailyStatus.REST_DAY, List.of(), null, List.of());
        assertEquals("Horario previsto: sin trabajo previsto",
                PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, restDay)).expectedHours());
    }

    @Test
    void holidayIsNamedAndHasNoExpectedWork() {
        DailyAttendance canaryIslandsDay = new DailyAttendance("EMP-001", WEDNESDAY, DailyStatus.HOLIDAY, "Día de Canarias", List.of(), List.of(),
                null, 0, 0, 0, List.of());
        PresenceSummary summary = PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, canaryIslandsDay));
        assertEquals("Jornada del 25/11/2026: Festivo (Día de Canarias)", summary.workday());
        assertEquals("Horario previsto: sin trabajo previsto", summary.expectedHours());
    }

    @Test
    void justifiedIncidentsShowTheirReason() {
        DailyAttendance justifiedAbsence = workday(DailyStatus.JUSTIFIED, List.of(hours(8, 15)), null,
                List.of(new Incident("EMP-001", WEDNESDAY, IncidentType.ABSENCE, 420).justifiedBecause("Cita médica")));
        PresenceSummary summary = PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, justifiedAbsence));
        assertEquals("Jornada del 25/11/2026: Jornada justificada", summary.workday());
        assertEquals(List.of("Ausencia de 7 h 00 min (justificada: Cita médica)"), summary.incidents());
    }

    @Test
    void employeeWithoutScheduleIsToldSo() {
        PresenceSummary summary = PresenceSummary.of(new CurrentPresence(OFFICE_WORKER, false, null, null));
        assertEquals("Sin horario asignado para hoy", summary.workday());
        assertEquals(List.of(), summary.incidents());
        assertEquals(Optional.empty(), summary.status());
    }
}
