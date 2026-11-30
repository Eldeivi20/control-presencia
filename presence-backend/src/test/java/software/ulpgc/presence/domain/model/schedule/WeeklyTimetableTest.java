package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.exceptions.OverlappingTimeSlotsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeeklyTimetableTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 11, 28);

    private static TimeSlot slot(int startHour, int endHour) {
        return TimeSlot.between(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    private static WeeklyTimetable weekdays(TimeSlot... slots) {
        return new WeeklyTimetable(WorkingDays.mondayToFriday(), List.of(slots));
    }

    @Test
    void workingDayExpectsEverySlotPlacedOnThatDate() {
        ExpectedWorkday monday = weekdays(slot(9, 13), slot(15, 18)).expectedWorkdayOn(MONDAY);
        assertEquals(List.of(
                new TimeInterval(MONDAY.atTime(9, 0), MONDAY.atTime(13, 0)),
                new TimeInterval(MONDAY.atTime(15, 0), MONDAY.atTime(18, 0))), monday.intervals());
        assertEquals(Duration.ofHours(7), monday.expectedDuration());
    }

    @Test
    void nonWorkingDayIsARestDay() {
        assertTrue(weekdays(slot(9, 13), slot(15, 18)).expectedWorkdayOn(SATURDAY).isRestDay());
    }

    @Test
    void slotsAreKeptInOrderOfStart() {
        assertEquals(List.of(slot(9, 13), slot(15, 18)), weekdays(slot(15, 18), slot(9, 13)).dailySlots());
    }

    @Test
    void overlappingSlotsAreRejected() {
        assertThrows(OverlappingTimeSlotsException.class, () -> weekdays(slot(10, 14), slot(13, 18)));
    }

    @Test
    void slotInvadingTheFirstSlotOfTheNextDayIsRejected() {
        assertThrows(OverlappingTimeSlotsException.class, () -> weekdays(slot(8, 14), slot(20, 9)));
    }

    @Test
    void timetableWithoutSlotsIsRejected() {
        assertThrows(MissingRequiredValueException.class, WeeklyTimetableTest::weekdays);
    }
}
