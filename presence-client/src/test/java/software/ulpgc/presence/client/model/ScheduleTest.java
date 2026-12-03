package software.ulpgc.presence.client.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTest {
    private static final Slot EIGHT_TO_THREE = new Slot(LocalTime.of(8, 0), LocalTime.of(15, 0));

    @Test
    void continuousScheduleHasASingleSlotAndNeitherCycleNorGuards() {
        Schedule office = Schedule.continuous("office", "Oficina", List.of(MONDAY, FRIDAY), EIGHT_TO_THREE);
        assertEquals(ScheduleType.CONTINUOUS, office.type());
        assertEquals(List.of(EIGHT_TO_THREE), office.slots());
        assertNull(office.cycle());
        assertNull(office.guards());
    }

    @Test
    void rotatingScheduleKeepsItsCycleStartAndItsRestDays() {
        Schedule ward = Schedule.rotatingShifts("ward", "Planta", LocalDate.of(2026, 11, 2),
                List.of(RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0)), RotationDay.restDay()));
        assertEquals(ScheduleType.ROTATING_SHIFTS, ward.type());
        assertTrue(ward.cycle().get(1).rest());
        assertNull(ward.workingDays());
    }

    @Test
    void onCallScheduleOnlyHasGuards() {
        Guard fullDay = new Guard(LocalDate.of(2026, 11, 7), LocalTime.of(8, 0), LocalTime.of(8, 0));
        Schedule guards = Schedule.onCall("guards", "Urgencias", List.of(fullDay));
        assertEquals(ScheduleType.ON_CALL, guards.type());
        assertEquals(List.of(fullDay), guards.guards());
        assertNull(guards.slots());
    }
}
