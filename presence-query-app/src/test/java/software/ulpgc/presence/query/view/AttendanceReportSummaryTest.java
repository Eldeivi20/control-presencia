package software.ulpgc.presence.query.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.view.Workdays.LATE_ARRIVAL;
import static software.ulpgc.presence.query.view.Workdays.OFFICE_WORKER;
import static software.ulpgc.presence.query.view.Workdays.WEDNESDAY;
import static software.ulpgc.presence.query.view.Workdays.lateArrival;

class AttendanceReportSummaryTest {
    private static final AttendanceReport TWO_WEEKS = new AttendanceReport(OFFICE_WORKER, WEDNESDAY.minusDays(13), WEDNESDAY,
            4200, 3757, -443, List.of(lateArrival()), List.of(LATE_ARRIVAL));

    @Test
    void headingNamesTheEmployeeAndThePeriod() {
        assertEquals("EMP-001 · Oficinista de prueba, del 12/11/2026 al 25/11/2026", AttendanceReportSummary.of(TWO_WEEKS).heading());
    }

    @Test
    void everyDayIsARowThatStartsWithItsWeekday() {
        ResultTable days = AttendanceReportSummary.of(TWO_WEEKS).days();
        assertEquals(List.of("Día", "Estado", "Horario previsto", "Tramos trabajados", "Trabajado", "Desviación", "Incidencias"), days.columns());
        assertEquals(new ResultRow(List.of("miércoles 25/11/2026", "Con incidencias", "08:00 a 15:00", "08:18 a 15:02", "6 h 44 min",
                "-16 min", "Retraso de 18 min"), Tone.ATTENTION), days.rows().getFirst());
    }

    @Test
    void totalsSumUpThePeriod() {
        assertEquals("Previsto: 70 h 00 min   ·   Trabajado: 62 h 37 min   ·   Desviación: -7 h 23 min   ·   1 incidencia",
                AttendanceReportSummary.of(TWO_WEEKS).totals());
    }

    @Test
    void justifiedIncidentsAreCountedApart() {
        AttendanceReport justifiedLateArrival = new AttendanceReport(OFFICE_WORKER, WEDNESDAY, WEDNESDAY, 420, 404, -16, List.of(lateArrival()),
                List.of(LATE_ARRIVAL.justifiedBecause("Tráfico"), LATE_ARRIVAL));
        assertEquals("Previsto: 7 h 00 min   ·   Trabajado: 6 h 44 min   ·   Desviación: -16 min   ·   2 incidencias (1 justificada)",
                AttendanceReportSummary.of(justifiedLateArrival).totals());
    }

    @Test
    void periodWithoutIncidentsSaysSo() {
        AttendanceReport quietDay = new AttendanceReport(OFFICE_WORKER, WEDNESDAY, WEDNESDAY, 420, 425, 5, List.of(), List.of());
        assertEquals("Previsto: 7 h 00 min   ·   Trabajado: 7 h 05 min   ·   Desviación: +5 min   ·   Sin incidencias",
                AttendanceReportSummary.of(quietDay).totals());
    }
}
