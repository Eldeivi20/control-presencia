package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.admin.view.SampleSchedules.EMERGENCY_GUARDS;
import static software.ulpgc.presence.admin.view.SampleSchedules.HOSPITAL_WARD;
import static software.ulpgc.presence.admin.view.SampleSchedules.OFFICE;
import static software.ulpgc.presence.admin.view.SampleSchedules.RESTAURANT;

class SchedulesTableTest {
    @Test
    void everyScheduleShowsItsCodeNameTypeAndDetail() {
        assertEquals(new ResultRow(List.of("office-continuous", "Oficina", "Horario corrido", "De lunes a viernes, de 08:00 a 15:00"), Tone.NEUTRAL),
                SchedulesTable.of(List.of(OFFICE)).rows().getFirst());
    }

    @Test
    void schedulesKeepTheOrderTheyCameInWithTheirTypeInSpanish() {
        List<String> types = SchedulesTable.of(List.of(OFFICE, RESTAURANT, HOSPITAL_WARD, EMERGENCY_GUARDS)).rows().stream()
                .map(row -> row.cells().get(2))
                .toList();
        assertEquals(List.of("Horario corrido", "Horario partido", "Turnos rotatorios", "Guardias"), types);
    }
}
