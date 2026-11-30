package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.ContinuousScheduleNeedsOneSlotException;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class ContinuousScheduleTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 11, 28);

    private final ContinuousSchedule office = ExampleSchedules.officeFromEightToThree();

    @Test
    void officeExpectsSevenHoursInARowOnWeekdays() {
        ExpectedWorkday monday = office.expectedWorkdayOn(MONDAY);
        assertEquals(List.of(new TimeInterval(MONDAY.atTime(8, 0), MONDAY.atTime(15, 0))), monday.intervals());
        assertEquals(Duration.ofHours(7), monday.expectedDuration());
    }

    @Test
    void officeIsClosedOnWeekends() {
        assertTrue(office.expectedWorkdayOn(SATURDAY).isRestDay());
    }

    @Test
    void workingHoursAreTheOnlyDailySlot() {
        assertEquals(hours(8, 15), office.workingHours());
    }

    @Test
    void continuousScheduleWithTwoDailySlotsIsRejected() {
        WeeklyTimetable twoSlots = new WeeklyTimetable(WorkingDays.mondayToFriday(), List.of(hours(8, 12), hours(13, 16)));
        assertThrows(ContinuousScheduleNeedsOneSlotException.class,
                () -> new ContinuousSchedule(new ScheduleId("office-two-slots"), "Two slots", twoSlots));
    }

    @Test
    void scheduleWithoutNameIsRejected() {
        assertThrows(MissingRequiredValueException.class,
                () -> ContinuousSchedule.of(new ScheduleId("office"), " ", WorkingDays.mondayToFriday(), hours(8, 15)));
    }
}
