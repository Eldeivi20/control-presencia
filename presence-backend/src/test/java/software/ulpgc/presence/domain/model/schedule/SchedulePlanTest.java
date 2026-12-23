package software.ulpgc.presence.domain.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.OverlappingAssignmentException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.calendar.HolidayCalendar;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulePlanTest {
    private static final EmployeeId NURSE = new EmployeeId("EMP-003");
    private static final LocalDate FIRST_OF_DECEMBER = LocalDate.of(2026, 12, 1);

    private final Schedule office = ExampleSchedules.officeFromEightToThree();
    private final Schedule hospital = ExampleSchedules.hospitalRotatingShifts();

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    private static DateRange november(int firstDay, int lastDay) {
        return new DateRange(november(firstDay), november(lastDay));
    }

    private static ScheduleAssignment assignment(Schedule schedule, DateRange period) {
        return new ScheduleAssignment(NURSE, schedule.id(), period);
    }

    private SchedulePlan officeFirstHalfThenHospital() {
        return SchedulePlan.empty(NURSE)
                .assign(assignment(office, november(1, 15)), office)
                .assign(assignment(hospital, november(16, 30)), hospital);
    }

    @Test
    void eachDateUsesTheScheduleAssignedToIt() {
        SchedulePlan plan = officeFirstHalfThenHospital();
        assertEquals(office, plan.scheduleOn(november(10)).orElseThrow());
        assertEquals(hospital, plan.scheduleOn(november(20)).orElseThrow());
    }

    @Test
    void expectedWorkdayComesFromTheAssignedSchedule() {
        SchedulePlan plan = officeFirstHalfThenHospital();
        assertEquals(Duration.ofHours(7), plan.on(november(9)).expectedDuration());
        assertEquals(Duration.ofHours(8), plan.on(november(18)).expectedDuration());
    }

    @Test
    void dateWithoutAssignmentIsNotCoveredAndExpectsNoWork() {
        SchedulePlan plan = officeFirstHalfThenHospital();
        assertFalse(plan.covers(FIRST_OF_DECEMBER));
        assertTrue(plan.on(FIRST_OF_DECEMBER).isRestDay());
    }

    @Test
    void officeRestsOnTheHolidaysOfItsWorkCenter() {
        HolidayCalendar holidays = new HolidayCalendar(List.of(Holiday.forWorkCenter(november(10), "Local holiday", "Head office")));
        ExpectedWorkday holiday = officeFirstHalfThenHospital().observing(holidays, "Head office").on(november(10));
        assertTrue(holiday.isHoliday());
        assertEquals(Duration.ZERO, holiday.expectedDuration());
    }

    @Test
    void holidaysOfOtherWorkCentersDoNotApply() {
        HolidayCalendar holidays = new HolidayCalendar(List.of(Holiday.forWorkCenter(november(10), "Local holiday", "Restaurant")));
        ExpectedWorkday workday = officeFirstHalfThenHospital().observing(holidays, "Head office").on(november(10));
        assertFalse(workday.isHoliday());
        assertEquals(Duration.ofHours(7), workday.expectedDuration());
    }

    @Test
    void rotatingShiftsKeepWorkingOnHolidays() {
        HolidayCalendar holidays = new HolidayCalendar(List.of(Holiday.forEveryWorkCenter(november(18), "Regional holiday")));
        ExpectedWorkday shift = officeFirstHalfThenHospital().observing(holidays, "Hospital ward").on(november(18));
        assertFalse(shift.isHoliday());
        assertEquals(Duration.ofHours(8), shift.expectedDuration());
    }

    @Test
    void overlappingAssignmentIsRejected() {
        assertThrows(OverlappingAssignmentException.class,
                () -> officeFirstHalfThenHospital().assign(assignment(office, november(15, 20)), office));
    }

    @Test
    void periodInsideTheAssignmentsIsCovered() {
        assertDoesNotThrow(() -> officeFirstHalfThenHospital().requireCoverageOf(november(10, 20)));
    }

    @Test
    void planWithoutAssignmentsHasNoScheduleAssigned() {
        assertThrows(ScheduleNotAssignedException.class,
                () -> SchedulePlan.empty(NURSE).requireCoverageOf(november(1, 7)));
    }

    @Test
    void periodReachingBeyondTheAssignmentsIsOutsideTheAssignmentPeriod() {
        assertThrows(DateOutsideAssignmentPeriodException.class,
                () -> officeFirstHalfThenHospital().requireCoverageOf(new DateRange(november(25), FIRST_OF_DECEMBER)));
    }
}
