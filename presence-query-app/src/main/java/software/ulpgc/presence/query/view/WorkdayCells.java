package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static software.ulpgc.presence.desktop.view.ResultTable.NO_VALUE;
import static software.ulpgc.presence.desktop.view.SpanishTexts.durationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.intervalsOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.signedDurationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.statusOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.timeOf;

final class WorkdayCells {
    static final List<String> COLUMNS = List.of("Estado", "Horario previsto", "Tramos trabajados", "Trabajado", "Desviación", "Incidencias");

    private WorkdayCells() {
    }

    static List<String> of(DailyAttendance day) {
        return List.of(
                statusOf(day.status()),
                orNoValue(intervalsOf(day.expected())),
                orNoValue(workedSlotsOf(day)),
                durationOf(day.workedMinutes()),
                signedDurationOf(day.deviationMinutes()),
                orNoValue(day.incidents().stream().map(SpanishTexts::incidentOf).collect(Collectors.joining(", "))));
    }

    static List<String> withoutSchedule() {
        return List.of("Sin horario asignado", NO_VALUE, NO_VALUE, NO_VALUE, NO_VALUE, NO_VALUE);
    }

    private static String workedSlotsOf(DailyAttendance day) {
        String closedSlots = intervalsOf(day.worked());
        return day.openClockIn()
                .map(since -> closedSlots.isEmpty() ? openSlotSince(since) : closedSlots + " y " + openSlotSince(since))
                .orElse(closedSlots);
    }

    private static String openSlotSince(LocalDateTime since) {
        return "desde " + timeOf(since) + " sin salida";
    }

    private static String orNoValue(String text) {
        return text.isEmpty() ? NO_VALUE : text;
    }
}
