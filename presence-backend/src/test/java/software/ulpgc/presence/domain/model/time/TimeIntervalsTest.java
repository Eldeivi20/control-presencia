package software.ulpgc.presence.domain.model.time;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeIntervalsTest {
    private static TimeInterval hours(int startHour, int endHour) {
        return new TimeInterval(LocalDateTime.of(2026, 11, 23, startHour, 0), LocalDateTime.of(2026, 11, 23, endHour, 0));
    }

    @Test
    void disjointIntervalsHaveNoOverlap() {
        assertFalse(TimeIntervals.anyOverlap(List.of(hours(17, 21), hours(10, 14))));
    }

    @Test
    void consecutiveShiftsThatOnlyTouchHaveNoOverlap() {
        assertFalse(TimeIntervals.anyOverlap(List.of(hours(7, 15), hours(15, 23))));
    }

    @Test
    void overlapIsFoundWhateverTheOrderOfTheIntervals() {
        assertTrue(TimeIntervals.anyOverlap(List.of(hours(13, 18), hours(8, 9), hours(10, 14))));
    }

    @Test
    void intervalsAreSortedByTheirStart() {
        assertEquals(List.of(hours(8, 9), hours(10, 14), hours(17, 21)),
                TimeIntervals.inChronologicalOrder(List.of(hours(17, 21), hours(8, 9), hours(10, 14))));
    }
}
