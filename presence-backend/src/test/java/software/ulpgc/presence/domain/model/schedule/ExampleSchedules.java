package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

final class ExampleSchedules {
    static final Shift MORNING = new Shift("Morning", hours(7, 15));
    static final Shift AFTERNOON = new Shift("Afternoon", hours(15, 23));
    static final Shift NIGHT = new Shift("Night", hours(23, 7));
    static final RestDay REST = new RestDay();
    static final LocalDate FIRST_MONDAY_OF_NOVEMBER = LocalDate.of(2026, 11, 2);
    static final TimeSlot FULL_DAY_GUARD = TimeSlot.startingAt(LocalTime.of(8, 0), Duration.ofHours(24));
    static final TimeSlot AFTERNOON_AND_NIGHT_GUARD = hours(15, 8);

    private ExampleSchedules() {
    }

    static TimeSlot hours(int startHour, int endHour) {
        return TimeSlot.between(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    static ContinuousSchedule officeFromEightToThree() {
        return ContinuousSchedule.of(
                new ScheduleId("office-continuous"),
                "Head office, Monday to Friday 08:00-15:00",
                WorkingDays.mondayToFriday(),
                hours(8, 15));
    }

    static SplitSchedule restaurantForLunchAndDinner() {
        return SplitSchedule.of(
                new ScheduleId("restaurant-split"),
                "Restaurant, Tuesday to Sunday 12:00-16:00 and 20:00-24:00",
                WorkingDays.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY),
                List.of(hours(12, 16), hours(20, 0)));
    }

    static RotatingShiftSchedule hospitalRotatingShifts() {
        return new RotatingShiftSchedule(
                new ScheduleId("hospital-rotating-shifts"),
                "Hospital ward, two mornings, two afternoons, two nights and two rest days",
                FIRST_MONDAY_OF_NOVEMBER,
                List.of(MORNING, MORNING, AFTERNOON, AFTERNOON, NIGHT, NIGHT, REST, REST));
    }

    static OnCallSchedule hospitalGuardsInNovember() {
        return new OnCallSchedule(
                new ScheduleId("hospital-guards-november"),
                "Emergency department guards, November",
                List.of(
                        new Guard(LocalDate.of(2026, 11, 7), FULL_DAY_GUARD),
                        new Guard(LocalDate.of(2026, 11, 18), AFTERNOON_AND_NIGHT_GUARD),
                        new Guard(LocalDate.of(2026, 11, 28), FULL_DAY_GUARD)));
    }
}
