package software.ulpgc.presence.domain.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkdayAttributionTest {
    private final WorkdayAttribution office = new WorkdayAttribution(ExampleSchedules.officeFromEightToThree()::expectedWorkdayOn);
    private final WorkdayAttribution hospital = new WorkdayAttribution(ExampleSchedules.hospitalRotatingShifts()::expectedWorkdayOn);

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    private static LocalDateTime november(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 11, day, hour, minute);
    }

    @Test
    void periodInsideTheExpectedSlotBelongsToThatDay() {
        assertEquals(november(23), office.workdayOf(new TimeInterval(november(23, 7, 58), november(23, 15, 2))));
    }

    @Test
    void nightShiftPeriodBelongsToTheDayTheShiftStarted() {
        assertEquals(november(6), hospital.workdayOf(new TimeInterval(november(6, 22, 50), november(7, 7, 5))));
    }

    @Test
    void arrivingAfterMidnightForANightShiftBelongsToThatNight() {
        assertEquals(november(6), hospital.workdayOf(new TimeInterval(november(7, 0, 10), november(7, 7, 0))));
    }

    @Test
    void periodOutsideAnyExpectedWorkBelongsToItsClockInDay() {
        assertEquals(november(28), office.workdayOf(new TimeInterval(november(28, 10, 0), november(28, 12, 0))));
    }

    @Test
    void openClockInBelongsToTheShiftItIsCovering() {
        assertEquals(november(6), hospital.workdayOfOpenClockIn(november(7, 0, 10), november(7, 1, 0)));
    }

    @Test
    void openClockInJustBeforeTheShiftStartsBelongsToItsClockInDay() {
        assertEquals(november(23), office.workdayOfOpenClockIn(november(23, 7, 50), november(23, 7, 55)));
    }
}
