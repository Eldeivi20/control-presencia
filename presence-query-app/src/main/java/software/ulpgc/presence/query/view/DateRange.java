package software.ulpgc.presence.query.view;

import java.time.LocalDate;

public record DateRange(LocalDate from, LocalDate to) {
    private static final int DAYS_IN_TWO_WEEKS = 14;

    public static DateRange twoWeeksEndingOn(LocalDate lastDay) {
        return new DateRange(lastDay.minusDays(DAYS_IN_TWO_WEEKS - 1), lastDay);
    }
}
