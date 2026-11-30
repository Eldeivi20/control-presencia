package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpectedWorkdayTest {
    private static final LocalDate TUESDAY = LocalDate.of(2026, 11, 24);

    private static TimeInterval hours(int startHour, int endHour) {
        return new TimeInterval(TUESDAY.atTime(startHour, 0), TUESDAY.atTime(endHour, 0));
    }

    @Test
    void restDayExpectsNoWork() {
        ExpectedWorkday restDay = ExpectedWorkday.restDay(TUESDAY);
        assertTrue(restDay.isRestDay());
        assertEquals(Duration.ZERO, restDay.expectedDuration());
    }

    @Test
    void expectedDurationAddsUpEveryInterval() {
        ExpectedWorkday splitDay = new ExpectedWorkday(TUESDAY, List.of(hours(12, 16), hours(20, 23)));
        assertFalse(splitDay.isRestDay());
        assertEquals(Duration.ofHours(7), splitDay.expectedDuration());
    }

    @Test
    void intervalsAreKeptInChronologicalOrder() {
        ExpectedWorkday splitDay = new ExpectedWorkday(TUESDAY, List.of(hours(20, 23), hours(12, 16)));
        assertEquals(List.of(hours(12, 16), hours(20, 23)), splitDay.intervals());
    }
}
