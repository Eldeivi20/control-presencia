package software.ulpgc.presence.desktop.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Interval;
import software.ulpgc.presence.client.model.Justification;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SpanishTextsTest {
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);

    private static DailyAttendance dayWith(DailyStatus status, String holiday) {
        return new DailyAttendance("EMP-001", WEDNESDAY, status, holiday, List.of(), List.of(), null, 0, 0, 0, List.of());
    }

    @Test
    void everyDailyStatusHasASpanishLabel() {
        Arrays.stream(DailyStatus.values()).forEach(status -> assertNotNull(SpanishTexts.statusOf(status)));
    }

    @Test
    void everyClockEventTypeHasASpanishLabel() {
        Arrays.stream(ClockEventType.values()).forEach(type -> assertNotNull(SpanishTexts.clockTypeOf(type)));
    }

    @Test
    void everyClockEventOriginHasASpanishLabel() {
        Arrays.stream(ClockEventOrigin.values()).forEach(origin -> assertNotNull(SpanishTexts.originOf(origin)));
        assertEquals("Corrección manual", SpanishTexts.originOf(ClockEventOrigin.MANUAL_CORRECTION));
    }

    @Test
    void everyIncidentTypeHasASpanishLabel() {
        Arrays.stream(IncidentType.values())
                .map(type -> SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, type, 0)))
                .forEach(text -> assertFalse(text.contains("null")));
        assertEquals("Salida temprana", SpanishTexts.incidentTypeOf(IncidentType.EARLY_DEPARTURE));
    }

    @Test
    void incidentWithDeviationIncludesIt() {
        assertEquals("Retraso de 20 min", SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 20)));
        assertEquals("Ausencia de 7 h 00 min", SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, IncidentType.ABSENCE, 420)));
    }

    @Test
    void justifiedIncidentsIncludeTheirReason() {
        assertEquals("Ausencia de 7 h 00 min (justificada: Cita médica)",
                SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, IncidentType.ABSENCE, 420).justifiedBecause("Cita médica")));
    }

    @Test
    void holidaysAreNamedNextToTheStatusOfTheDay() {
        assertEquals("Festivo (Día de Canarias)", SpanishTexts.statusOf(dayWith(DailyStatus.HOLIDAY, "Día de Canarias")));
        assertEquals("Con incidencias en festivo (Día de Canarias)", SpanishTexts.statusOf(dayWith(DailyStatus.WITH_INCIDENTS, "Día de Canarias")));
        assertEquals("Jornada justificada", SpanishTexts.statusOf(dayWith(DailyStatus.JUSTIFIED, null)));
    }

    @Test
    void holidaysOfEveryWorkCenterAndJustificationsOfEveryIncidentSayIt() {
        assertEquals("Todos los centros", SpanishTexts.workCenterOf(Holiday.forEveryWorkCenter(WEDNESDAY, "Fiesta")));
        assertEquals("Restaurante", SpanishTexts.workCenterOf(Holiday.forWorkCenter(WEDNESDAY, "Fiesta", "Restaurante")));
        assertEquals("Todas las incidencias", SpanishTexts.incidentsCoveredBy(Justification.ofEveryIncident("EMP-001", WEDNESDAY, WEDNESDAY, "Huelga")));
        assertEquals("Retraso", SpanishTexts.incidentsCoveredBy(
                Justification.ofIncidentType("EMP-001", WEDNESDAY, WEDNESDAY, IncidentType.LATE_ARRIVAL, "Tráfico")));
    }

    @Test
    void auditActionsAreTranslatedAndUnknownOnesAreKeptAsTheyCame() {
        assertEquals("Fichaje registrado", SpanishTexts.auditActionOf("CLOCK_EVENT_REGISTERED"));
        assertEquals("Festivo declarado", SpanishTexts.auditActionOf("HOLIDAY_DECLARED"));
        assertEquals("Incidencias justificadas", SpanishTexts.auditActionOf("INCIDENTS_JUSTIFIED"));
        assertEquals("BADGE_PRINTED", SpanishTexts.auditActionOf("BADGE_PRINTED"));
    }

    @Test
    void employeesAreNamedWithTheirCode() {
        assertEquals("EMP-001 · Oficinista de prueba", SpanishTexts.employeeOf(new Employee("EMP-001", "Oficinista de prueba", "Oficina central")));
    }

    @Test
    void durationsAreWrittenInHoursAndMinutes() {
        assertEquals("45 min", SpanishTexts.durationOf(45));
        assertEquals("7 h 04 min", SpanishTexts.durationOf(424));
        assertEquals("-7 h 23 min", SpanishTexts.durationOf(-443));
    }

    @Test
    void signedDurationsShowThePlusSign() {
        assertEquals("+4 min", SpanishTexts.signedDurationOf(4));
        assertEquals("-16 min", SpanishTexts.signedDurationOf(-16));
        assertEquals("0 min", SpanishTexts.signedDurationOf(0));
    }

    @Test
    void daysIncludeTheirWeekdayAndMomentsTheirSeconds() {
        assertEquals("miércoles 25/11/2026", SpanishTexts.dayOf(WEDNESDAY));
        assertEquals("25/11/2026 08:18:05", SpanishTexts.dateTimeOf(WEDNESDAY.atTime(8, 18, 5)));
    }

    @Test
    void timesOfDayLeaveOutTheSeconds() {
        assertEquals("08:18", SpanishTexts.timeOf(LocalTime.of(8, 18, 40)));
        assertEquals("00:00", SpanishTexts.timeOf(LocalTime.MIDNIGHT));
    }

    @Test
    void intervalsAreJoinedInTheOrderTheyCome() {
        List<Interval> splitShift = List.of(
                new Interval(WEDNESDAY.atTime(12, 0), WEDNESDAY.atTime(16, 0)),
                new Interval(WEDNESDAY.atTime(20, 0), WEDNESDAY.plusDays(1).atStartOfDay()));
        assertEquals("12:00 a 16:00 y 20:00 a 00:00", SpanishTexts.intervalsOf(splitShift));
        assertEquals("", SpanishTexts.intervalsOf(List.of()));
    }

    @Test
    void scheduleRulesBrokenInTheBackendAreExplainedInSpanish() {
        Stream.of("EMPLOYEE_ALREADY_EXISTS", "SCHEDULE_NOT_FOUND", "SCHEDULE_ALREADY_EXISTS", "OVERLAPPING_ASSIGNMENT",
                        "NO_WORKING_DAYS", "CONTINUOUS_SCHEDULE_NEEDS_ONE_SLOT", "SPLIT_SCHEDULE_NEEDS_TWO_SLOTS", "OVERLAPPING_TIME_SLOTS",
                        "ROTATION_WITHOUT_SHIFTS", "OVERLAPPING_SHIFTS", "ON_CALL_SCHEDULE_WITHOUT_GUARDS", "OVERLAPPING_GUARDS",
                        "HOLIDAY_ALREADY_DECLARED", "WORK_CENTER_NOT_FOUND", "OVERLAPPING_JUSTIFICATION")
                .map(errorCode -> SpanishTexts.problemOf(new BackendRejectedRequestException(422, errorCode, "Rule broken")))
                .forEach(problem -> assertFalse(problem.contains("Rule broken"), problem));
        assertEquals("Un horario partido necesita al menos dos tramos al día.", SpanishTexts.problemOf(new BackendRejectedRequestException(
                422, "SPLIT_SCHEDULE_NEEDS_TWO_SLOTS", "A split schedule needs at least two daily time slots, but has 1")));
    }

    @Test
    void unknownErrorCodesKeepTheExplanationOfTheBackend() {
        assertEquals("El backend rechazó la operación: Something new went wrong",
                SpanishTexts.problemOf(new BackendRejectedRequestException(422, "SOMETHING_NEW", "Something new went wrong")));
    }

    @Test
    void knownErrorCodesAreExplainedInSpanish() {
        assertEquals("Esta persona no tiene ningún horario asignado.",
                SpanishTexts.problemOf(new BackendRejectedRequestException(422, "SCHEDULE_NOT_ASSIGNED", "Employee EMP-005 has no schedule assigned")));
        assertEquals("La fecha final del periodo no puede ser anterior a la inicial.",
                SpanishTexts.problemOf(new BackendRejectedRequestException(400, "INVALID_DATE_RANGE", "End 2026-11-01 is before start 2026-11-25")));
    }
}
