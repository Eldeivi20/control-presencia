package software.ulpgc.presence.desktop.view;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DateRangeTest {
    @Test
    void twoWeeksEndOnTheGivenDayAndStartThirteenDaysBefore() {
        assertEquals(new DateRange(LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 25)),
                DateRange.twoWeeksEndingOn(LocalDate.of(2026, 11, 25)));
    }
}
