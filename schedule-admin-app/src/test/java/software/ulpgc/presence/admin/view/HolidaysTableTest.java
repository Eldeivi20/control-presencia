package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HolidaysTableTest {
    private static final Holiday CHRISTMAS = Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Natividad del Señor");
    private static final Holiday LOCAL_HOLIDAY = Holiday.forWorkCenter(LocalDate.of(2026, 6, 24), "Fiesta local", "Oficina central");

    @Test
    void holidayShowsItsDayItsNameAndWhereItIsObserved() {
        assertEquals(new ResultRow(List.of("viernes 25/12/2026", "Natividad del Señor", "Todos los centros"), Tone.NEUTRAL),
                HolidaysTable.of(List.of(CHRISTMAS)).rows().getFirst());
    }

    @Test
    void holidaysAreOrderedByDate() {
        ResultTable holidays = HolidaysTable.of(List.of(CHRISTMAS, LOCAL_HOLIDAY));
        assertEquals(List.of("Fecha", "Festivo", "Centro de trabajo"), holidays.columns());
        assertEquals(List.of("Oficina central", "Todos los centros"), holidays.rows().stream().map(row -> row.cells().get(2)).toList());
    }
}
