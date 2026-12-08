package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.ScheduleType;

import java.time.DayOfWeek;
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
    void weekdaysAreWrittenInSpanishAndCanStartASentence() {
        assertEquals("miércoles", AdministrationTexts.weekdayOf(DayOfWeek.WEDNESDAY));
        assertEquals("Sábado", AdministrationTexts.capitalized(AdministrationTexts.weekdayOf(DayOfWeek.SATURDAY)));
        assertEquals("", AdministrationTexts.capitalized(""));
    }
}
