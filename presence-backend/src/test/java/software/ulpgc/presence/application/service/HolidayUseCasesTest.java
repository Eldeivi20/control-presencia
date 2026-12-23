package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.WorkCenterNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.application.port.in.AttendanceReport;
import software.ulpgc.presence.domain.exceptions.HolidayAlreadyDeclaredException;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NURSE;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.WAITER;

class HolidayUseCasesTest {
    private static final LocalDate THURSDAY_26 = LocalDate.of(2026, 11, 26);
    private static final DateRange MONDAY_23_TO_FRIDAY_27 = new DateRange(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 27));

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(LocalDateTime.of(2026, 11, 30, 10, 0));
    private final DeclareHolidayService declareHoliday = new DeclareHolidayService(system.personnelFiles, system.holidays);
    private final QueryAttendanceService attendance = new QueryAttendanceService(system.personnelFiles, system.evaluator, system.timeProvider);

    private DailyAttendance thursdayOf(EmployeeId employeeId) {
        return attendance.attendanceOf(employeeId, DateRange.singleDay(THURSDAY_26)).days().getFirst();
    }

    @Test
    void declaredHolidaysAreListedInOrderOfDate() {
        Holiday christmas = Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Christmas");
        Holiday localHoliday = Holiday.forWorkCenter(THURSDAY_26, "Local holiday", "Head office");
        declareHoliday.declare(christmas);
        declareHoliday.declare(localHoliday);
        assertEquals(List.of(localHoliday, christmas), new ListHolidaysService(system.personnelFiles).listHolidays());
    }

    @Test
    void holidayOfAWorkCenterWithoutEmployeesIsRejected() {
        assertThrows(WorkCenterNotFoundException.class,
                () -> declareHoliday.declare(Holiday.forWorkCenter(THURSDAY_26, "Local holiday", "Head ofice")));
    }

    @Test
    void holidayThatCoincidesWithAnotherOneOfTheSameWorkCenterIsRejected() {
        declareHoliday.declare(Holiday.forEveryWorkCenter(THURSDAY_26, "Regional holiday"));
        assertThrows(HolidayAlreadyDeclaredException.class,
                () -> declareHoliday.declare(Holiday.forWorkCenter(THURSDAY_26, "Local holiday", "Restaurant")));
        assertEquals(1, system.holidays.findAll().size());
    }

    @Test
    void officeWorkerIsNotExpectedOnAHolidayOfTheOffice() {
        declareHoliday.declare(Holiday.forWorkCenter(THURSDAY_26, "Local holiday", "Head office"));
        AttendanceReport report = attendance.attendanceOf(OFFICE_WORKER, MONDAY_23_TO_FRIDAY_27);
        assertEquals(List.of(DailyStatus.ABSENT, DailyStatus.ABSENT, DailyStatus.ABSENT, DailyStatus.HOLIDAY, DailyStatus.ABSENT),
                report.days().stream().map(DailyAttendance::status).toList());
        assertEquals(Duration.ofHours(28), report.expectedDuration());
        assertEquals(4, report.incidents().size());
    }

    @Test
    void localHolidayOfTheOfficeDoesNotCloseTheRestaurant() {
        declareHoliday.declare(Holiday.forWorkCenter(THURSDAY_26, "Local holiday", "Head office"));
        assertEquals(DailyStatus.ABSENT, thursdayOf(WAITER).status());
    }

    @Test
    void nurseOnRotatingShiftsIsExpectedEvenOnAHolidayOfEveryWorkCenter() {
        declareHoliday.declare(Holiday.forEveryWorkCenter(THURSDAY_26, "Regional holiday"));
        DailyAttendance thursday = thursdayOf(NURSE);
        assertFalse(thursday.workday().expected().isHoliday());
        assertEquals(Duration.ofHours(8), thursday.workday().expectedDuration());
    }
}
