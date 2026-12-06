package software.ulpgc.presence.attendance.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SpanishTextsTest {
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);

    @Test
    void everyDailyStatusHasASpanishLabel() {
        Arrays.stream(DailyStatus.values()).forEach(status -> assertNotNull(SpanishTexts.statusOf(status)));
    }

    @Test
    void everyClockEventTypeHasASpanishLabel() {
        Arrays.stream(ClockEventType.values()).forEach(type -> assertNotNull(SpanishTexts.clockTypeOf(type)));
    }

    @Test
    void everyIncidentTypeHasASpanishLabel() {
        Arrays.stream(IncidentType.values())
                .map(type -> SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, type, 0)))
                .forEach(text -> assertFalse(text.contains("null")));
    }

    @Test
    void incidentWithDeviationIncludesIt() {
        assertEquals("Retraso de 20 min", SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 20)));
        assertEquals("Ausencia de 7 h 00 min", SpanishTexts.incidentOf(new Incident("EMP-001", WEDNESDAY, IncidentType.ABSENCE, 420)));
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
    void knownErrorCodesAreExplainedInSpanish() {
        assertEquals("Esta persona no tiene ningún horario asignado.",
                SpanishTexts.problemOf(new BackendRejectedRequestException(422, "SCHEDULE_NOT_ASSIGNED", "Employee EMP-005 has no schedule assigned")));
    }
}
