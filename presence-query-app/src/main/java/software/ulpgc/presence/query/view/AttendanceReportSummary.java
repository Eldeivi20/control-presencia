package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;
import java.util.stream.Stream;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.dayOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.durationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.employeeOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.signedDurationOf;

public record AttendanceReportSummary(String heading, ResultTable days, String totals) {
    public static final List<String> COLUMNS = Stream.concat(Stream.of("Día"), WorkdayCells.COLUMNS.stream()).toList();
    private static final String SEPARATOR = "   ·   ";

    public static AttendanceReportSummary of(AttendanceReport report) {
        return new AttendanceReportSummary(
                headingOf(report),
                new ResultTable(COLUMNS, report.days().stream().map(AttendanceReportSummary::rowOf).toList()),
                totalsOf(report));
    }

    private static String headingOf(AttendanceReport report) {
        return employeeOf(report.employee()) + ", del " + dateOf(report.from()) + " al " + dateOf(report.to());
    }

    private static ResultRow rowOf(DailyAttendance day) {
        return new ResultRow(Stream.concat(Stream.of(dayOf(day.date())), WorkdayCells.of(day).stream()).toList(), Tone.of(day.status()));
    }

    private static String totalsOf(AttendanceReport report) {
        return "Previsto: " + durationOf(report.expectedMinutes())
                + SEPARATOR + "Trabajado: " + durationOf(report.workedMinutes())
                + SEPARATOR + "Desviación: " + signedDurationOf(report.deviationMinutes())
                + SEPARATOR + incidentCountOf(report.incidents());
    }

    private static String incidentCountOf(List<Incident> incidents) {
        long justified = incidents.stream().filter(Incident::isJustified).count();
        String count = switch (incidents.size()) {
            case 0 -> "Sin incidencias";
            case 1 -> "1 incidencia";
            default -> incidents.size() + " incidencias";
        };
        return justified == 0 ? count : count + " (" + justifiedCountOf(justified) + ")";
    }

    private static String justifiedCountOf(long justified) {
        return justified == 1 ? "1 justificada" : justified + " justificadas";
    }
}
