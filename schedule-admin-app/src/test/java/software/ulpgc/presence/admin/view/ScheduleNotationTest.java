package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Slot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScheduleNotationTest {
    private static final LocalTime EIGHT = LocalTime.of(8, 0);

    @Test
    void slotsAreSeparatedByCommasAndMayEndAtMidnight() {
        assertEquals(List.of(new Slot(LocalTime.of(12, 0), LocalTime.of(16, 0)), new Slot(LocalTime.of(20, 0), LocalTime.MIDNIGHT)),
                ScheduleNotation.slotsIn("12:00-16:00, 20:00-24:00"));
        assertEquals(List.of(new Slot(EIGHT, LocalTime.of(15, 0))), ScheduleNotation.slotsIn(" 8:00 - 15:00 "));
    }

    @Test
    void blankTextHasNoSlots() {
        assertEquals(List.of(), ScheduleNotation.slotsIn("  "));
    }

    @Test
    void unreadableSlotIsExplained() {
        assertEquals("No se entiende el tramo «8-15». Escribe cada tramo como 08:00-15:00 y sepáralos con comas.",
                assertThrows(UnreadableScheduleException.class, () -> ScheduleNotation.slotsIn("08:00-15:00, 8-15")).getMessage());
        assertThrows(UnreadableScheduleException.class, () -> ScheduleNotation.slotsIn("25:00-26:00"));
    }

    @Test
    void cycleHasOneShiftOrRestDayPerLine() {
        assertEquals(List.of(
                        RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0)),
                        RotationDay.shift("Turno de noche", LocalTime.of(23, 0), LocalTime.of(7, 0)),
                        RotationDay.restDay()),
                ScheduleNotation.cycleIn("Mañana 07:00-15:00\nTurno de noche 23:00-07:00\n\n  descanso  "));
    }

    @Test
    void shiftWithoutNameIsExplained() {
        assertEquals("No se entiende el día del ciclo «07:00-15:00». Escribe un día por línea: un turno como «Mañana 07:00-15:00» o «Descanso».",
                assertThrows(UnreadableScheduleException.class, () -> ScheduleNotation.cycleIn("07:00-15:00")).getMessage());
    }

    @Test
    void guardsHaveOneDateAndSlotPerLine() {
        assertEquals(List.of(new Guard(LocalDate.of(2026, 11, 28), EIGHT, EIGHT), new Guard(LocalDate.of(2026, 12, 2), LocalTime.of(15, 0), EIGHT)),
                ScheduleNotation.guardsIn("28/11/2026 08:00-08:00\r\n2/12/2026 15:00-08:00"));
    }

    @Test
    void impossibleGuardDateIsExplained() {
        assertEquals("No se entiende la guardia «31/02/2026 08:00-08:00». Escribe una guardia por línea, como «28/11/2026 08:00-08:00».",
                assertThrows(UnreadableScheduleException.class, () -> ScheduleNotation.guardsIn("31/02/2026 08:00-08:00")).getMessage());
    }
}
