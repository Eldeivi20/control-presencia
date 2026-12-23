package software.ulpgc.presence.domain.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentJustifications;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.attendance.WorkdayRecord;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkday;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkdayEvaluatorTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 11, 28);
    private static final PunctualityTolerance FIVE_MINUTES = PunctualityTolerance.ofMinutes(5);

    private final ContinuousSchedule office = ExampleSchedules.officeFromEightToThree();

    private static LocalDateTime monday(int hour, int minute) {
        return MONDAY.atTime(hour, minute);
    }

    private static TimeInterval worked(LocalDateTime clockIn, LocalDateTime clockOut) {
        return new TimeInterval(clockIn, clockOut);
    }

    private static Incident incident(LocalDate day, IncidentType type, Duration deviation) {
        return new Incident(OFFICE_WORKER, day, type, deviation);
    }

    private static Justification justificationOnMonday(IncidentType type, String reason) {
        return Justification.ofIncidentType(OFFICE_WORKER, DateRange.singleDay(MONDAY), type, reason);
    }

    private static DailyAttendance evaluate(ExpectedWorkday expected, IncidentJustifications justifications, LocalDateTime now,
                                            Optional<LocalDateTime> openClockIn, TimeInterval... workedIntervals) {
        WorkdayRecord workday = new WorkdayRecord(OFFICE_WORKER, expected, List.of(workedIntervals), openClockIn);
        return new WorkdayEvaluator(FIVE_MINUTES, justifications, now).evaluate(workday);
    }

    private DailyAttendance evaluate(LocalDate day, LocalDateTime now, Optional<LocalDateTime> openClockIn, TimeInterval... workedIntervals) {
        return evaluate(office.expectedWorkdayOn(day), IncidentJustifications.none(), now, openClockIn, workedIntervals);
    }

    private DailyAttendance evaluateMondayJustifiedBy(Justification justification, TimeInterval... workedIntervals) {
        return evaluate(office.expectedWorkdayOn(MONDAY), new IncidentJustifications(List.of(justification)), monday(18, 0), Optional.empty(), workedIntervals);
    }

    private static DailyAttendance evaluateHolidayOnMonday(TimeInterval... workedIntervals) {
        ExpectedWorkday holiday = ExpectedWorkday.holiday(Holiday.forEveryWorkCenter(MONDAY, "Regional holiday"));
        return evaluate(holiday, IncidentJustifications.none(), monday(18, 0), Optional.empty(), workedIntervals);
    }

    @Test
    void punctualDayIsCompliantAndCountsTheExtraMinutes() {
        DailyAttendance attendance = evaluate(MONDAY, monday(18, 0), Optional.empty(), worked(monday(7, 58), monday(15, 2)));
        assertEquals(DailyStatus.COMPLIANT, attendance.status());
        assertEquals(List.of(), attendance.incidents());
        assertEquals(Duration.ofHours(7).plusMinutes(4), attendance.workday().workedDuration());
        assertEquals(Duration.ofMinutes(4), attendance.workday().deviation());
    }

    @Test
    void arrivingWithinTheToleranceIsNotLate() {
        DailyAttendance attendance = evaluate(MONDAY, monday(18, 0), Optional.empty(), worked(monday(8, 4), monday(15, 0)));
        assertEquals(DailyStatus.COMPLIANT, attendance.status());
    }

    @Test
    void arrivingBeyondTheToleranceIsALateArrival() {
        DailyAttendance attendance = evaluate(MONDAY, monday(18, 0), Optional.empty(), worked(monday(8, 20), monday(15, 0)));
        assertEquals(DailyStatus.WITH_INCIDENTS, attendance.status());
        assertEquals(List.of(incident(MONDAY, IncidentType.LATE_ARRIVAL, Duration.ofMinutes(20))), attendance.incidents());
        assertEquals(Duration.ofMinutes(-20), attendance.workday().deviation());
    }

    @Test
    void leavingEarlyIsAnIncidentOnceTheSlotIsOver() {
        DailyAttendance attendance = evaluate(MONDAY, monday(18, 0), Optional.empty(), worked(monday(8, 0), monday(13, 0)));
        assertEquals(List.of(incident(MONDAY, IncidentType.EARLY_DEPARTURE, Duration.ofHours(2))), attendance.incidents());
    }

    @Test
    void leavingIsNotJudgedWhileTheSlotLasts() {
        DailyAttendance attendance = evaluate(MONDAY, monday(14, 0), Optional.empty(), worked(monday(8, 0), monday(13, 0)));
        assertEquals(DailyStatus.COMPLIANT, attendance.status());
    }

    @Test
    void noClockingAfterTheExpectedStartIsAnAbsence() {
        DailyAttendance attendance = evaluate(MONDAY, monday(18, 0), Optional.empty());
        assertEquals(DailyStatus.ABSENT, attendance.status());
        assertEquals(List.of(incident(MONDAY, IncidentType.ABSENCE, Duration.ofHours(7))), attendance.incidents());
        assertEquals(Duration.ofHours(-7), attendance.workday().deviation());
    }

    @Test
    void noClockingBeforeTheExpectedStartHasNotStartedYet() {
        DailyAttendance attendance = evaluate(MONDAY, monday(7, 30), Optional.empty());
        assertEquals(DailyStatus.NOT_STARTED, attendance.status());
        assertEquals(List.of(), attendance.incidents());
    }

    @Test
    void openClockInDuringTheSlotIsPresent() {
        DailyAttendance attendance = evaluate(MONDAY, monday(10, 0), Optional.of(monday(7, 55)));
        assertEquals(DailyStatus.PRESENT, attendance.status());
        assertEquals(List.of(), attendance.incidents());
    }

    @Test
    void lateOpenClockInIsPresentWithALateArrival() {
        DailyAttendance attendance = evaluate(MONDAY, monday(10, 0), Optional.of(monday(8, 30)));
        assertEquals(DailyStatus.PRESENT, attendance.status());
        assertEquals(List.of(incident(MONDAY, IncidentType.LATE_ARRIVAL, Duration.ofMinutes(30))), attendance.incidents());
    }

    @Test
    void openClockInAfterTheSlotEndsIsAPendingClockOut() {
        DailyAttendance attendance = evaluate(MONDAY, monday(16, 0), Optional.of(monday(7, 55)));
        assertEquals(DailyStatus.PENDING_CLOCK_OUT, attendance.status());
        assertEquals(List.of(Incident.withoutDeviation(OFFICE_WORKER, MONDAY, IncidentType.MISSING_CLOCK_OUT)), attendance.incidents());
    }

    @Test
    void restDayWithoutClockingsIsARestDay() {
        DailyAttendance attendance = evaluate(SATURDAY, SATURDAY.atTime(18, 0), Optional.empty());
        assertEquals(DailyStatus.REST_DAY, attendance.status());
        assertEquals(List.of(), attendance.incidents());
    }

    @Test
    void workingOnARestDayIsWorkOutsideTheSchedule() {
        DailyAttendance attendance = evaluate(SATURDAY, SATURDAY.atTime(18, 0), Optional.empty(),
                worked(SATURDAY.atTime(10, 0), SATURDAY.atTime(12, 0)));
        assertEquals(DailyStatus.WITH_INCIDENTS, attendance.status());
        assertEquals(List.of(incident(SATURDAY, IncidentType.WORK_OUTSIDE_SCHEDULE, Duration.ofHours(2))), attendance.incidents());
    }

    @Test
    void holidayWithoutClockingsIsAHolidayWithNothingExpected() {
        DailyAttendance attendance = evaluateHolidayOnMonday();
        assertEquals(DailyStatus.HOLIDAY, attendance.status());
        assertEquals(List.of(), attendance.incidents());
        assertEquals(Duration.ZERO, attendance.workday().deviation());
    }

    @Test
    void workingOnAHolidayIsWorkOutsideTheSchedule() {
        DailyAttendance attendance = evaluateHolidayOnMonday(worked(monday(9, 0), monday(11, 0)));
        assertEquals(DailyStatus.WITH_INCIDENTS, attendance.status());
        assertEquals(List.of(incident(MONDAY, IncidentType.WORK_OUTSIDE_SCHEDULE, Duration.ofHours(2))), attendance.incidents());
    }

    @Test
    void justifiedLateArrivalKeepsItsDeviationAndLeavesTheDayJustified() {
        DailyAttendance attendance = evaluateMondayJustifiedBy(
                justificationOnMonday(IncidentType.LATE_ARRIVAL, "Medical appointment"), worked(monday(9, 30), monday(15, 0)));
        assertEquals(DailyStatus.JUSTIFIED, attendance.status());
        assertEquals(List.of(incident(MONDAY, IncidentType.LATE_ARRIVAL, Duration.ofMinutes(90)).justifiedBecause("Medical appointment")),
                attendance.incidents());
        assertEquals(Duration.ofMinutes(-90), attendance.workday().deviation());
    }

    @Test
    void justifiedAbsenceIsNoLongerAnAbsentDay() {
        DailyAttendance attendance = evaluateMondayJustifiedBy(Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(MONDAY), "Sick leave"));
        assertEquals(DailyStatus.JUSTIFIED, attendance.status());
        assertEquals(Duration.ofHours(-7), attendance.workday().deviation());
    }

    @Test
    void justifyingOnlySomeIncidentsKeepsTheDayWithIncidents() {
        DailyAttendance attendance = evaluateMondayJustifiedBy(
                justificationOnMonday(IncidentType.LATE_ARRIVAL, "Medical appointment"), worked(monday(9, 30), monday(13, 0)));
        assertEquals(DailyStatus.WITH_INCIDENTS, attendance.status());
        assertEquals(List.of(true, false), attendance.incidents().stream().map(Incident::isJustified).toList());
    }
}
