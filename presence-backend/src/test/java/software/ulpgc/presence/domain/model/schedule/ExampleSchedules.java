package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

final class ExampleSchedules {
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
}
