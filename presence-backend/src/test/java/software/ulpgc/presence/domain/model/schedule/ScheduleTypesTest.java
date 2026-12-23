package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTypesTest {
    private static final LocalDate SATURDAY_7 = LocalDate.of(2026, 11, 7);
    private static final LocalDate WEDNESDAY_18 = LocalDate.of(2026, 11, 18);
    private static final DateRange NOVEMBER = new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

    private final List<Schedule> officeRestaurantHospitalAndGuards = List.of(
            ExampleSchedules.officeFromEightToThree(),
            ExampleSchedules.restaurantForLunchAndDinner(),
            ExampleSchedules.hospitalRotatingShifts(),
            ExampleSchedules.hospitalGuardsInNovember());

    private List<Duration> expectedHoursOn(LocalDate date) {
        return officeRestaurantHospitalAndGuards.stream()
                .map(schedule -> schedule.expectedWorkdayOn(date).expectedDuration())
                .toList();
    }

    @Test
    void onASaturdayEachScheduleTypeAppliesItsOwnRules() {
        assertEquals(List.of(Duration.ZERO, Duration.ofHours(8), Duration.ofHours(8), Duration.ofHours(24)),
                expectedHoursOn(SATURDAY_7));
    }

    @Test
    void onAWednesdayEachScheduleTypeAppliesItsOwnRules() {
        assertEquals(List.of(Duration.ofHours(7), Duration.ofHours(8), Duration.ofHours(8), Duration.ofHours(17)),
                expectedHoursOn(WEDNESDAY_18));
    }

    @Test
    void officeAndRestaurantRestOnHolidaysWhileShiftsAndGuardsKeepTheServiceRunning() {
        assertEquals(List.of(true, true, false, false), officeRestaurantHospitalAndGuards.stream()
                .map(Schedule::restsOnHolidays)
                .toList());
    }

    @Test
    void everyExpectedIntervalStartsOnTheDateItBelongsTo() {
        boolean everyIntervalStartsOnItsWorkday = officeRestaurantHospitalAndGuards.stream()
                .flatMap(schedule -> NOVEMBER.days().map(schedule::expectedWorkdayOn))
                .allMatch(workday -> workday.intervals().stream()
                        .allMatch(interval -> interval.start().toLocalDate().equals(workday.date())));
        assertTrue(everyIntervalStartsOnItsWorkday);
    }
}
