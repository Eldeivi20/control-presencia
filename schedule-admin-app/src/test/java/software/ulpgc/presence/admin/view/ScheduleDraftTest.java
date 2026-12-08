package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.ScheduleType;
import software.ulpgc.presence.client.model.Slot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleDraftTest {
    private static final List<DayOfWeek> WEEKDAYS = List.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY);
    private static final LocalDate CYCLE_START = LocalDate.of(2026, 11, 2);

    @Test
    void continuousScheduleTakesItsWorkingDaysAndSlot() {
        ScheduleDraft office = new ScheduleDraft(ScheduleType.CONTINUOUS, " office ", " Oficina ", WEEKDAYS, "08:00-15:00", CYCLE_START, "", "");
        assertEquals(Schedule.continuous("office", "Oficina", WEEKDAYS, new Slot(LocalTime.of(8, 0), LocalTime.of(15, 0))), office.toSchedule());
    }

    @Test
    void splitScheduleTakesEverySlot() {
        List<DayOfWeek> openingDays = List.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY);
        ScheduleDraft shop = new ScheduleDraft(ScheduleType.SPLIT, "shop", "Tienda", openingDays, "10:00-14:00, 17:00-21:00", CYCLE_START, "", "");
        assertEquals(Schedule.split("shop", "Tienda", openingDays, List.of(
                        new Slot(LocalTime.of(10, 0), LocalTime.of(14, 0)), new Slot(LocalTime.of(17, 0), LocalTime.of(21, 0)))),
                shop.toSchedule());
    }

    @Test
    void rotatingShiftsTakeTheirCycleAndWhenItStarts() {
        ScheduleDraft ward = new ScheduleDraft(ScheduleType.ROTATING_SHIFTS, "ward", "Planta", List.of(), "", CYCLE_START,
                "Mañana 07:00-15:00\nDescanso", "");
        assertEquals(Schedule.rotatingShifts("ward", "Planta", CYCLE_START,
                        List.of(RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0)), RotationDay.restDay())),
                ward.toSchedule());
    }

    @Test
    void onCallScheduleTakesItsGuards() {
        ScheduleDraft emergencies = new ScheduleDraft(ScheduleType.ON_CALL, "guards", "Urgencias", List.of(), "", CYCLE_START, "",
                "28/11/2026 08:00-08:00");
        assertEquals(Schedule.onCall("guards", "Urgencias", List.of(new Guard(LocalDate.of(2026, 11, 28), LocalTime.of(8, 0), LocalTime.of(8, 0)))),
                emergencies.toSchedule());
    }
}
