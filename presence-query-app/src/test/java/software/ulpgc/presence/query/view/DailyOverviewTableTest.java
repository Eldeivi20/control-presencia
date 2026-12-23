package software.ulpgc.presence.query.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.view.Workdays.OFFICE_WORKER;
import static software.ulpgc.presence.query.view.Workdays.UNASSIGNED_WORKER;
import static software.ulpgc.presence.query.view.Workdays.WEDNESDAY;
import static software.ulpgc.presence.query.view.Workdays.holiday;
import static software.ulpgc.presence.query.view.Workdays.lateArrival;
import static software.ulpgc.presence.query.view.Workdays.slot;
import static software.ulpgc.presence.query.view.Workdays.stillInsideSince;

class DailyOverviewTableTest {
    @Test
    void everyEmployeeIsARowWithHowTheirWorkdayWent() {
        ResultTable table = DailyOverviewTable.of(List.of(new EmployeeDailyAttendance(OFFICE_WORKER, true, lateArrival())));
        assertEquals(List.of("Persona", "Centro", "Estado", "Horario previsto", "Tramos trabajados", "Trabajado", "Desviación", "Incidencias"),
                table.columns());
        assertEquals(new ResultRow(List.of("EMP-001 · Oficinista de prueba", "Oficina central", "Con incidencias", "08:00 a 15:00",
                        "08:18 a 15:02", "6 h 44 min", "-16 min", "Retraso de 18 min"), Tone.ATTENTION),
                table.rows().getFirst());
    }

    @Test
    void employeeWithoutScheduleThatDayIsShownAsSuch() {
        ResultRow row = DailyOverviewTable.of(List.of(new EmployeeDailyAttendance(UNASSIGNED_WORKER, false, null))).rows().getFirst();
        assertEquals(List.of("EMP-005 · Persona sin horario asignado", "Oficina central", "Sin horario asignado", "—", "—", "—", "—", "—"),
                row.cells());
        assertEquals(Tone.NEUTRAL, row.tone());
    }

    @Test
    void holidayIsShownWithItsName() {
        ResultRow row = DailyOverviewTable.of(List.of(new EmployeeDailyAttendance(OFFICE_WORKER, true, holiday("Día de Canarias")))).rows().getFirst();
        assertEquals("Festivo (Día de Canarias)", row.cells().get(2));
        assertEquals(Tone.NEUTRAL, row.tone());
    }

    @Test
    void openClockInIsShownAfterTheClosedSlots() {
        DailyAttendance backFromLunch = stillInsideSince(WEDNESDAY.atTime(13, 0), List.of(slot(8, 0, 12, 0)));
        ResultRow row = DailyOverviewTable.of(List.of(new EmployeeDailyAttendance(OFFICE_WORKER, true, backFromLunch))).rows().getFirst();
        assertEquals("08:00 a 12:00 y desde 13:00 sin salida", row.cells().get(4));
        assertEquals(Tone.POSITIVE, row.tone());
    }
}
