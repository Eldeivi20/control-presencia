package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.OnCallScheduleWithoutGuardsException;
import software.ulpgc.presence.domain.exceptions.OverlappingGuardsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.FULL_DAY_GUARD;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class OnCallScheduleTest {
    private final OnCallSchedule guards = ExampleSchedules.hospitalGuardsInNovember();

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    @Test
    void weekendGuardLastsTwentyFourHours() {
        ExpectedWorkday saturday = guards.expectedWorkdayOn(november(7));
        assertEquals(List.of(new TimeInterval(november(7).atTime(8, 0), november(8).atTime(8, 0))), saturday.intervals());
        assertEquals(Duration.ofHours(24), saturday.expectedDuration());
    }

    @Test
    void weekdayGuardStartsInTheAfternoonAndEndsTheNextMorning() {
        ExpectedWorkday wednesday = guards.expectedWorkdayOn(november(18));
        assertEquals(List.of(new TimeInterval(november(18).atTime(15, 0), november(19).atTime(8, 0))), wednesday.intervals());
        assertEquals(Duration.ofHours(17), wednesday.expectedDuration());
    }

    @Test
    void dayWhenAGuardEndsExpectsNoNewWork() {
        assertTrue(guards.expectedWorkdayOn(november(8)).isRestDay());
    }

    @Test
    void dayWithoutGuardExpectsNoWork() {
        assertTrue(guards.expectedWorkdayOn(november(10)).isRestDay());
    }

    @Test
    void guardsAreKeptInChronologicalOrder() {
        OnCallSchedule unordered = new OnCallSchedule(new ScheduleId("guards"), "Unordered",
                List.of(new Guard(november(20), FULL_DAY_GUARD), new Guard(november(3), FULL_DAY_GUARD)));
        assertEquals(november(3), unordered.guards().getFirst().date());
    }

    @Test
    void guardStartingBeforeThePreviousOneEndsIsRejected() {
        assertThrows(OverlappingGuardsException.class, () -> new OnCallSchedule(new ScheduleId("guards"), "Overlapping",
                List.of(new Guard(november(7), FULL_DAY_GUARD), new Guard(november(8), hours(7, 15)))));
    }

    @Test
    void onCallScheduleWithoutGuardsIsRejected() {
        assertThrows(OnCallScheduleWithoutGuardsException.class,
                () -> new OnCallSchedule(new ScheduleId("guards"), "No guards", List.of()));
    }
}
