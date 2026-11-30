package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.NoWorkingDaysException;

import java.time.LocalDate;
import java.util.Set;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkingDaysTest {
    private static final LocalDate MONDAY_23 = LocalDate.of(2026, 11, 23);
    private static final LocalDate FRIDAY_27 = LocalDate.of(2026, 11, 27);
    private static final LocalDate SATURDAY_28 = LocalDate.of(2026, 11, 28);
    private static final LocalDate SUNDAY_29 = LocalDate.of(2026, 11, 29);

    @Test
    void mondayToFridayIncludesWeekdaysButNotWeekends() {
        WorkingDays weekdays = WorkingDays.mondayToFriday();
        assertTrue(weekdays.includes(MONDAY_23));
        assertTrue(weekdays.includes(FRIDAY_27));
        assertFalse(weekdays.includes(SATURDAY_28));
        assertFalse(weekdays.includes(SUNDAY_29));
    }

    @Test
    void customWorkingDaysIncludeOnlyTheChosenDays() {
        WorkingDays closedOnMondays = WorkingDays.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY);
        assertFalse(closedOnMondays.includes(MONDAY_23));
        assertTrue(closedOnMondays.includes(SUNDAY_29));
    }

    @Test
    void emptyWorkingDaysAreRejected() {
        assertThrows(NoWorkingDaysException.class, () -> new WorkingDays(Set.of()));
    }
}
