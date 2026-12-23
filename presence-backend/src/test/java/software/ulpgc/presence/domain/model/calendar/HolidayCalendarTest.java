package software.ulpgc.presence.domain.model.calendar;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.HolidayAlreadyDeclaredException;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HolidayCalendarTest {
    private static final LocalDate CHRISTMAS = LocalDate.of(2026, 12, 25);
    private static final LocalDate IMMACULATE_CONCEPTION = LocalDate.of(2026, 12, 8);
    private static final Holiday CHRISTMAS_EVERYWHERE = Holiday.forEveryWorkCenter(CHRISTMAS, "Christmas");
    private static final Holiday OFFICE_LOCAL_HOLIDAY = Holiday.forWorkCenter(IMMACULATE_CONCEPTION, "Local holiday", "Head office");

    private final HolidayCalendar calendar = HolidayCalendar.empty().declare(CHRISTMAS_EVERYWHERE).declare(OFFICE_LOCAL_HOLIDAY);

    @Test
    void holidayForEveryWorkCenterAppliesToAnyOfThem() {
        assertEquals(Optional.of(CHRISTMAS_EVERYWHERE), calendar.holidayOn(CHRISTMAS, "Restaurant"));
        assertEquals(Optional.of(CHRISTMAS_EVERYWHERE), calendar.holidayOn(CHRISTMAS, "Head office"));
    }

    @Test
    void localHolidayAppliesOnlyToItsWorkCenter() {
        assertEquals(Optional.of(OFFICE_LOCAL_HOLIDAY), calendar.holidayOn(IMMACULATE_CONCEPTION, "Head office"));
        assertEquals(Optional.empty(), calendar.holidayOn(IMMACULATE_CONCEPTION, "Restaurant"));
    }

    @Test
    void ordinaryDayIsNoHoliday() {
        assertEquals(Optional.empty(), calendar.holidayOn(CHRISTMAS.minusDays(1), "Head office"));
    }

    @Test
    void holidaysAreKeptInOrderOfDate() {
        assertEquals(List.of(OFFICE_LOCAL_HOLIDAY, CHRISTMAS_EVERYWHERE), calendar.holidays());
    }

    @Test
    void sameWorkCenterCannotHaveTwoHolidaysOnTheSameDay() {
        assertThrows(HolidayAlreadyDeclaredException.class,
                () -> calendar.declare(Holiday.forWorkCenter(IMMACULATE_CONCEPTION, "Another holiday", "Head office")));
    }

    @Test
    void localHolidayCannotRepeatAHolidayOfEveryWorkCenter() {
        assertThrows(HolidayAlreadyDeclaredException.class,
                () -> calendar.declare(Holiday.forWorkCenter(CHRISTMAS, "Christmas at the restaurant", "Restaurant")));
    }

    @Test
    void holidayOfEveryWorkCenterCannotRepeatALocalHoliday() {
        assertThrows(HolidayAlreadyDeclaredException.class,
                () -> calendar.declare(Holiday.forEveryWorkCenter(IMMACULATE_CONCEPTION, "Immaculate Conception")));
    }

    @Test
    void differentWorkCentersMayHaveTheirOwnHolidayOnTheSameDay() {
        assertDoesNotThrow(() -> calendar.declare(Holiday.forWorkCenter(IMMACULATE_CONCEPTION, "Local holiday", "Restaurant")));
    }

    @Test
    void holidayNeedsANameAndAWorkCenterWhenItIsLocal() {
        assertThrows(MissingRequiredValueException.class, () -> Holiday.forEveryWorkCenter(CHRISTMAS, " "));
        assertThrows(MissingRequiredValueException.class, () -> Holiday.forWorkCenter(CHRISTMAS, "Christmas", ""));
    }
}
