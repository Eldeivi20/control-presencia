package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.ScheduleType;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static software.ulpgc.presence.admin.view.SampleSchedules.OFFICE;

class AdministrationTextsTest {
    @Test
    void everyScheduleTypeHasASpanishLabel() {
        Arrays.stream(ScheduleType.values()).forEach(type -> assertNotNull(AdministrationTexts.scheduleTypeOf(type)));
        assertEquals("Turnos rotatorios", AdministrationTexts.scheduleTypeOf(ScheduleType.ROTATING_SHIFTS));
    }

    @Test
    void schedulesAreNamedWithTheirCode() {
        assertEquals("office-continuous · Oficina", AdministrationTexts.scheduleOf(OFFICE));
    }

    @Test
    void declaredHolidaysSayWhereTheyAreObserved() {
        assertEquals("Se ha declarado festivo el 24/12/2026 (Nochebuena) para todos los centros.",
                AdministrationTexts.declaredHolidayOf(Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 24), "Nochebuena")));
        assertEquals("Se ha declarado festivo el 07/12/2026 (Cierre por reformas) para el centro Restaurante.",
                AdministrationTexts.declaredHolidayOf(Holiday.forWorkCenter(LocalDate.of(2026, 12, 7), "Cierre por reformas", "Restaurante")));
    }

    @Test
    void weekdaysAreWrittenInSpanishAndCanStartASentence() {
        assertEquals("miércoles", AdministrationTexts.weekdayOf(DayOfWeek.WEDNESDAY));
        assertEquals("Sábado", AdministrationTexts.capitalized(AdministrationTexts.weekdayOf(DayOfWeek.SATURDAY)));
        assertEquals("", AdministrationTexts.capitalized(""));
    }
}
