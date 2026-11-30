package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalTime;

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
}
