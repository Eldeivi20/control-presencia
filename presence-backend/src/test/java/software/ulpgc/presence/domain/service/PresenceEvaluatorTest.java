package software.ulpgc.presence.domain.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.attendance.AttendanceTimeline;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentJustifications;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.calendar.HolidayCalendar;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkdays;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.SchedulePlan;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresenceEvaluatorTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final EmployeeId NURSE = new EmployeeId("EMP-003");
    private static final EmployeeId DOCTOR = new EmployeeId("EMP-004");

    private static final ExpectedWorkdays OFFICE = ExampleSchedules.officeFromEightToThree()::expectedWorkdayOn;
    private static final ExpectedWorkdays RESTAURANT = ExampleSchedules.restaurantForLunchAndDinner()::expectedWorkdayOn;
    private static final ExpectedWorkdays HOSPITAL_WARD = ExampleSchedules.hospitalRotatingShifts()::expectedWorkdayOn;
    private static final ExpectedWorkdays EMERGENCY_GUARDS = ExampleSchedules.hospitalGuardsInNovember()::expectedWorkdayOn;
    private static final IncidentJustifications NO_JUSTIFICATIONS = IncidentJustifications.none();

    private final PresenceEvaluator evaluator = new PresenceEvaluator(PunctualityTolerance.ofMinutes(5));

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    private static LocalDateTime november(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 11, day, hour, minute);
    }

    private static AttendanceTimeline clockings(EmployeeId employeeId, LocalDateTime... alternatingClockInsAndClockOuts) {
        List<ClockEvent> events = IntStream.range(0, alternatingClockInsAndClockOuts.length)
                .mapToObj(index -> index % 2 == 0
                        ? ClockEvent.clockIn(employeeId, alternatingClockInsAndClockOuts[index], ClockEventOrigin.ATTENDANCE_APP)
                        : ClockEvent.clockOut(employeeId, alternatingClockInsAndClockOuts[index], ClockEventOrigin.ATTENDANCE_APP))
                .toList();
        return new AttendanceTimeline(employeeId, events);
    }

    @Test
    void lateReturnForDinnerIsALateArrivalInTheSecondSlot() {
        AttendanceTimeline waiter = clockings(WAITER,
                november(24, 11, 58), november(24, 16, 0), november(24, 20, 15), november(25, 0, 0));
        DailyAttendance tuesday = evaluator.evaluateDay(waiter, RESTAURANT, NO_JUSTIFICATIONS, november(24), november(25, 1, 0));
        assertEquals(List.of(new Incident(WAITER, november(24), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(15))), tuesday.incidents());
        assertEquals(Duration.ofHours(7).plusMinutes(47), tuesday.workday().workedDuration());
        assertEquals(Duration.ofMinutes(-13), tuesday.workday().deviation());
    }

    @Test
    void skippingDinnerIsAnAbsenceOfThatSlotOnly() {
        AttendanceTimeline waiter = clockings(WAITER, november(24, 12, 0), november(24, 16, 0));
        DailyAttendance tuesday = evaluator.evaluateDay(waiter, RESTAURANT, NO_JUSTIFICATIONS, november(24), november(25, 1, 0));
        assertEquals(DailyStatus.WITH_INCIDENTS, tuesday.status());
        assertEquals(List.of(new Incident(WAITER, november(24), IncidentType.ABSENCE, Duration.ofHours(4))), tuesday.incidents());
    }

    @Test
    void nightShiftCountsForTheDayItStarted() {
        AttendanceTimeline nurse = clockings(NURSE, november(6, 22, 50), november(7, 7, 5));
        List<DailyAttendance> friday6AndSaturday7 = evaluator.evaluatePeriod(
                nurse, HOSPITAL_WARD, NO_JUSTIFICATIONS, new DateRange(november(6), november(7)), november(7, 12, 0));
        assertEquals(DailyStatus.COMPLIANT, friday6AndSaturday7.get(0).status());
        assertEquals(Duration.ofHours(8).plusMinutes(15), friday6AndSaturday7.get(0).workday().workedDuration());
        assertEquals(DailyStatus.NOT_STARTED, friday6AndSaturday7.get(1).status());
    }

    @Test
    void clockingInAfterMidnightIsALateArrivalForThePreviousNight() {
        AttendanceTimeline nurse = clockings(NURSE, november(7, 0, 10), november(7, 7, 0));
        List<DailyAttendance> friday6AndSaturday7 = evaluator.evaluatePeriod(
                nurse, HOSPITAL_WARD, NO_JUSTIFICATIONS, new DateRange(november(6), november(7)), november(7, 12, 0));
        assertEquals(List.of(new Incident(NURSE, november(6), IncidentType.LATE_ARRIVAL, Duration.ofMinutes(70))),
                friday6AndSaturday7.get(0).incidents());
        assertEquals(DailyStatus.NOT_STARTED, friday6AndSaturday7.get(1).status());
    }

    @Test
    void fullyCoveredTwentyFourHourGuardIsCompliant() {
        AttendanceTimeline doctor = clockings(DOCTOR, november(7, 7, 55), november(8, 8, 10));
        DailyAttendance guardDay = evaluator.evaluateDay(doctor, EMERGENCY_GUARDS, NO_JUSTIFICATIONS, november(7), november(8, 9, 0));
        assertEquals(DailyStatus.COMPLIANT, guardDay.status());
        assertEquals(Duration.ofHours(24).plusMinutes(15), guardDay.workday().workedDuration());
        assertEquals(Duration.ofMinutes(15), guardDay.workday().deviation());
    }

    @Test
    void stillClockedInAfterTheGuardEndsIsAPendingClockOut() {
        AttendanceTimeline doctor = clockings(DOCTOR, november(7, 7, 55));
        DailyAttendance guardDay = evaluator.evaluateDay(doctor, EMERGENCY_GUARDS, NO_JUSTIFICATIONS, november(7), november(8, 9, 0));
        assertEquals(DailyStatus.PENDING_CLOCK_OUT, guardDay.status());
        assertEquals(List.of(Incident.withoutDeviation(DOCTOR, november(7), IncidentType.MISSING_CLOCK_OUT)), guardDay.incidents());
    }

    @Test
    void periodEvaluationGivesOneResultPerDay() {
        AttendanceTimeline officeWorker = clockings(OFFICE_WORKER, november(23, 7, 58), november(23, 15, 0));
        List<DailyStatus> mondayToSunday = evaluator.evaluatePeriod(
                        officeWorker, OFFICE, NO_JUSTIFICATIONS, new DateRange(november(23), november(29)), november(30, 10, 0)).stream()
                .map(DailyAttendance::status)
                .toList();
        assertEquals(List.of(
                DailyStatus.COMPLIANT,
                DailyStatus.ABSENT, DailyStatus.ABSENT, DailyStatus.ABSENT, DailyStatus.ABSENT,
                DailyStatus.REST_DAY, DailyStatus.REST_DAY), mondayToSunday);
    }

    @Test
    void officeHolidayIsNeitherExpectedWorkNorAnAbsence() {
        ContinuousSchedule office = ExampleSchedules.officeFromEightToThree();
        ExpectedWorkdays officeWithAHolidayOnWednesday = SchedulePlan.empty(OFFICE_WORKER)
                .assign(new ScheduleAssignment(OFFICE_WORKER, office.id(), new DateRange(november(1), november(30))), office)
                .observing(new HolidayCalendar(List.of(Holiday.forEveryWorkCenter(november(25), "Regional holiday"))), "Head office");
        List<DailyAttendance> mondayToFriday = evaluator.evaluatePeriod(
                clockings(OFFICE_WORKER), officeWithAHolidayOnWednesday, NO_JUSTIFICATIONS, new DateRange(november(23), november(27)), november(28, 10, 0));
        assertEquals(List.of(DailyStatus.ABSENT, DailyStatus.ABSENT, DailyStatus.HOLIDAY, DailyStatus.ABSENT, DailyStatus.ABSENT),
                mondayToFriday.stream().map(DailyAttendance::status).toList());
        assertEquals(Duration.ofHours(28), mondayToFriday.stream()
                .map(day -> day.workday().expectedDuration())
                .reduce(Duration.ZERO, Duration::plus));
    }

    @Test
    void sickLeaveJustifiesTheAbsencesOfItsOwnDaysOnly() {
        IncidentJustifications sickLeave = new IncidentJustifications(List.of(Justification.ofIncidentType(
                OFFICE_WORKER, new DateRange(november(23), november(25)), IncidentType.ABSENCE, "Sick leave")));
        List<DailyStatus> mondayToFriday = evaluator.evaluatePeriod(
                        clockings(OFFICE_WORKER), OFFICE, sickLeave, new DateRange(november(23), november(27)), november(28, 10, 0)).stream()
                .map(DailyAttendance::status)
                .toList();
        assertEquals(List.of(
                DailyStatus.JUSTIFIED, DailyStatus.JUSTIFIED, DailyStatus.JUSTIFIED,
                DailyStatus.ABSENT, DailyStatus.ABSENT), mondayToFriday);
    }
}
