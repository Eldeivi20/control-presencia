package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.Slot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

final class SampleSchedules {
    static final List<DayOfWeek> MONDAY_TO_FRIDAY = List.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY);
    static final Slot MORNING = slot(8, 15);

    static final Schedule OFFICE = Schedule.continuous("office-continuous", "Oficina", MONDAY_TO_FRIDAY, MORNING);
    static final Schedule RESTAURANT = Schedule.split("restaurant-split", "Restaurante",
            List.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY), List.of(slot(12, 16), slot(20, 0)));
    static final Schedule HOSPITAL_WARD = Schedule.rotatingShifts("hospital-rotating-shifts", "Planta", LocalDate.of(2026, 11, 2),
            List.of(shift("Mañana", 7, 15), shift("Mañana", 7, 15), shift("Tarde", 15, 23), shift("Tarde", 15, 23),
                    shift("Noche", 23, 7), shift("Noche", 23, 7), RotationDay.restDay(), RotationDay.restDay()));
    static final Schedule EMERGENCY_GUARDS = Schedule.onCall("emergency-guards", "Urgencias", List.of(
            guard(LocalDate.of(2026, 12, 2), 15, 8), guard(LocalDate.of(2026, 11, 25), 15, 8), guard(LocalDate.of(2026, 11, 28), 8, 8)));

    private SampleSchedules() {
    }

    static Slot slot(int startHour, int endHour) {
        return new Slot(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    static Schedule officeWorking(List<DayOfWeek> workingDays) {
        return Schedule.continuous("office-continuous", "Oficina", workingDays, MORNING);
    }

    static Guard guard(LocalDate date, int startHour, int endHour) {
        return new Guard(date, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    private static RotationDay shift(String name, int startHour, int endHour) {
        return RotationDay.shift(name, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }
}
