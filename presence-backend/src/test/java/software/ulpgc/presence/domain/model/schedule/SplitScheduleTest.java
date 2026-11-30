package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.OverlappingTimeSlotsException;
import software.ulpgc.presence.domain.exceptions.SplitScheduleNeedsTwoSlotsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class SplitScheduleTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate TUESDAY = LocalDate.of(2026, 11, 24);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);

    private final SplitSchedule restaurant = ExampleSchedules.restaurantForLunchAndDinner();

    @Test
    void restaurantExpectsALunchSlotAndADinnerSlot() {
        ExpectedWorkday tuesday = restaurant.expectedWorkdayOn(TUESDAY);
        assertEquals(List.of(
                new TimeInterval(TUESDAY.atTime(12, 0), TUESDAY.atTime(16, 0)),
                new TimeInterval(TUESDAY.atTime(20, 0), WEDNESDAY.atStartOfDay())), tuesday.intervals());
        assertEquals(Duration.ofHours(8), tuesday.expectedDuration());
    }

    @Test
    void restaurantIsClosedOnMondays() {
        assertTrue(restaurant.expectedWorkdayOn(MONDAY).isRestDay());
    }

    @Test
    void splitScheduleWithASingleSlotIsRejected() {
        assertThrows(SplitScheduleNeedsTwoSlotsException.class,
                () -> SplitSchedule.of(new ScheduleId("shop"), "Single slot", WorkingDays.mondayToFriday(), List.of(hours(10, 14))));
    }

    @Test
    void splitScheduleWithOverlappingSlotsIsRejected() {
        assertThrows(OverlappingTimeSlotsException.class,
                () -> SplitSchedule.of(new ScheduleId("shop"), "Overlapping", WorkingDays.mondayToFriday(), List.of(hours(10, 14), hours(13, 20))));
    }
}
