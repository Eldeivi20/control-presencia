package software.ulpgc.presence.attendance.view;

import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.durationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.signedDurationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.statusOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.timeOf;

public record PresenceSummary(String headline,
                              boolean clockedIn,
                              String workday,
                              String expectedHours,
                              String workedTime,
                              List<String> incidents,
                              Optional<DailyStatus> status) {

    public static PresenceSummary of(CurrentPresence presence) {
        Optional<DailyAttendance> workday = presence.workday();
        return new PresenceSummary(
                headlineOf(presence),
                presence.clockedIn(),
                workday.map(PresenceSummary::workdayOf).orElse("Sin horario asignado para hoy"),
                workday.map(PresenceSummary::expectedHoursOf).orElse(""),
                workday.map(PresenceSummary::workedTimeOf).orElse(""),
                workday.map(PresenceSummary::incidentsOf).orElse(List.of()),
                workday.map(DailyAttendance::status));
    }

    private static String headlineOf(CurrentPresence presence) {
        return presence.openClockIn()
                .map(since -> "Dentro desde el " + dateOf(since.toLocalDate()) + " a las " + timeOf(since))
                .orElse("Fuera");
    }

    private static String workdayOf(DailyAttendance day) {
        return "Jornada del " + dateOf(day.date()) + ": " + statusOf(day.status());
    }

    private static String expectedHoursOf(DailyAttendance day) {
        if (day.expected().isEmpty()) return "Horario previsto: sin trabajo previsto";
        return "Horario previsto: " + day.expected().stream()
                .map(interval -> timeOf(interval.start()) + " a " + timeOf(interval.end()))
                .collect(Collectors.joining(" y "));
    }

    private static String workedTimeOf(DailyAttendance day) {
        return "Trabajado: " + durationOf(day.workedMinutes()) + " de " + durationOf(day.expectedMinutes())
                + " (desviación " + signedDurationOf(day.deviationMinutes()) + ")";
    }

    private static List<String> incidentsOf(DailyAttendance day) {
        return day.incidents().stream().map(SpanishTexts::incidentOf).toList();
    }
}
