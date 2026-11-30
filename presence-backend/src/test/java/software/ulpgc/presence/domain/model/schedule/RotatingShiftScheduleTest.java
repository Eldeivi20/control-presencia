package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.OverlappingShiftsException;
import software.ulpgc.presence.domain.exceptions.RotationWithoutShiftsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.AFTERNOON;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.FIRST_MONDAY_OF_NOVEMBER;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.MORNING;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.NIGHT;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.REST;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class RotatingShiftScheduleTest {
    private final RotatingShiftSchedule hospital = ExampleSchedules.hospitalRotatingShifts();

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    @Test
    void cycleFollowsMorningsAfternoonsNightsAndRestDays() {
        assertEquals(MORNING, hospital.rotationDayOn(november(2)));
        assertEquals(MORNING, hospital.rotationDayOn(november(3)));
        assertEquals(AFTERNOON, hospital.rotationDayOn(november(4)));
        assertEquals(NIGHT, hospital.rotationDayOn(november(7)));
        assertEquals(REST, hospital.rotationDayOn(november(9)));
    }

    @Test
    void morningShiftIsExpectedFromSevenToThree() {
        assertEquals(List.of(new TimeInterval(november(2).atTime(7, 0), november(2).atTime(15, 0))),
                hospital.expectedWorkdayOn(november(2)).intervals());
    }

    @Test
    void nightShiftBelongsToTheDayItStartsAndEndsTheNextMorning() {
        assertEquals(List.of(new TimeInterval(november(6).atTime(23, 0), november(7).atTime(7, 0))),
                hospital.expectedWorkdayOn(november(6)).intervals());
    }

    @Test
    void restDaysExpectNoWork() {
        assertTrue(hospital.expectedWorkdayOn(november(8)).isRestDay());
        assertTrue(hospital.expectedWorkdayOn(november(9)).isRestDay());
    }

    @Test
    void cycleStartsAgainAfterItsLastDay() {
        assertEquals(8, hospital.cycleLength());
        assertEquals(MORNING, hospital.rotationDayOn(november(10)));
    }

    @Test
    void datesBeforeTheCycleStartFollowTheSameRotation() {
        assertEquals(REST, hospital.rotationDayOn(FIRST_MONDAY_OF_NOVEMBER.minusDays(1)));
        assertEquals(MORNING, hospital.rotationDayOn(FIRST_MONDAY_OF_NOVEMBER.minusDays(8)));
    }

    @Test
    void rotationWithOnlyRestDaysIsRejected() {
        assertThrows(RotationWithoutShiftsException.class,
                () -> new RotatingShiftSchedule(new ScheduleId("idle"), "Idle", FIRST_MONDAY_OF_NOVEMBER, List.of(REST, REST)));
    }

    @Test
    void emptyRotationIsRejected() {
        assertThrows(RotationWithoutShiftsException.class,
                () -> new RotatingShiftSchedule(new ScheduleId("empty"), "Empty", FIRST_MONDAY_OF_NOVEMBER, List.of()));
    }

    @Test
    void shiftStartingBeforeThePreviousNightEndsIsRejected() {
        Shift earlyMorning = new Shift("Early morning", hours(6, 14));
        assertThrows(OverlappingShiftsException.class,
                () -> new RotatingShiftSchedule(new ScheduleId("tired"), "Tired", FIRST_MONDAY_OF_NOVEMBER, List.of(NIGHT, earlyMorning)));
    }
}
