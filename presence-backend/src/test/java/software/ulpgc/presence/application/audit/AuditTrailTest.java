package software.ulpgc.presence.application.audit;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeAlreadyExistsException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.application.port.in.AssignScheduleUseCase;
import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.application.port.in.DeclareHolidayUseCase;
import software.ulpgc.presence.application.port.in.DefineScheduleUseCase;
import software.ulpgc.presence.application.port.in.JustifyIncidentsUseCase;
import software.ulpgc.presence.application.port.in.RegisterClockEventUseCase;
import software.ulpgc.presence.application.port.in.RegisterEmployeeUseCase;
import software.ulpgc.presence.application.service.AssignScheduleService;
import software.ulpgc.presence.application.service.DeclareHolidayService;
import software.ulpgc.presence.application.service.DefineScheduleService;
import software.ulpgc.presence.application.service.JustifyIncidentsService;
import software.ulpgc.presence.application.service.QueryAuditTrailService;
import software.ulpgc.presence.application.service.RegisterClockEventService;
import software.ulpgc.presence.application.service.RegisterEmployeeService;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NOVEMBER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class AuditTrailTest {
    private static final LocalDateTime MONDAY_AT_8 = LocalDateTime.of(2026, 11, 23, 8, 0);

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(MONDAY_AT_8);
    private final RegisterEmployeeUseCase registerEmployee = new AuditedEmployeeRegistration(
            new RegisterEmployeeService(system.employees), system.auditTrail, system.timeProvider);
    private final DefineScheduleUseCase defineSchedule = new AuditedScheduleDefinition(
            new DefineScheduleService(system.schedules), system.auditTrail, system.timeProvider);
    private final AssignScheduleUseCase assignSchedule = new AuditedScheduleAssignment(
            new AssignScheduleService(system.personnelFiles, system.assignments), system.auditTrail, system.timeProvider);
    private final RegisterClockEventUseCase registerClockEvent = new AuditedClockEventRegistration(
            new RegisterClockEventService(system.personnelFiles, system.clockEvents, system.timeProvider), system.auditTrail, system.timeProvider);
    private final DeclareHolidayUseCase declareHoliday = new AuditedHolidayDeclaration(
            new DeclareHolidayService(system.personnelFiles, system.holidays), system.auditTrail, system.timeProvider);
    private final JustifyIncidentsUseCase justifyIncidents = new AuditedIncidentJustification(
            new JustifyIncidentsService(system.personnelFiles, system.justifications), system.auditTrail, system.timeProvider);

    private List<AuditEntry> auditEntriesOfNovember() {
        return new QueryAuditTrailService(system.auditTrail).entriesIn(NOVEMBER);
    }

    @Test
    void registeringAnEmployeeLeavesAnAuditEntry() {
        registerEmployee.register(new Employee(new EmployeeId("EMP-006"), "Shop assistant F", "Shop"));
        assertEquals(List.of(new AuditEntry(MONDAY_AT_8, AuditAction.EMPLOYEE_REGISTERED, "EMP-006", "Shop assistant F in Shop")),
                auditEntriesOfNovember());
    }

    @Test
    void definingAScheduleLeavesAnAuditEntry() {
        defineSchedule.define(SplitSchedule.of(new ScheduleId("shop-split"), "Shop", WorkingDays.mondayToFriday(), List.of(hours(10, 14), hours(17, 20))));
        assertEquals(List.of(new AuditEntry(MONDAY_AT_8, AuditAction.SCHEDULE_DEFINED, "shop-split", "Shop")),
                auditEntriesOfNovember());
    }

    @Test
    void assigningAScheduleLeavesAnAuditEntry() {
        assignSchedule.assign(new ScheduleAssignment(NEWCOMER, new ScheduleId("office-continuous"), NOVEMBER));
        assertEquals(List.of(new AuditEntry(MONDAY_AT_8, AuditAction.SCHEDULE_ASSIGNED, "EMP-005",
                        "Schedule office-continuous from 2026-11-01 to 2026-11-30")),
                auditEntriesOfNovember());
    }

    @Test
    void registeringAClockEventLeavesAnAuditEntryWithItsTypeTimeAndOrigin() {
        registerClockEvent.register(ClockEventRequest.atCurrentTime(OFFICE_WORKER, ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP));
        assertEquals(List.of(new AuditEntry(MONDAY_AT_8, AuditAction.CLOCK_EVENT_REGISTERED, "EMP-001",
                        "CLOCK_IN at 2026-11-23T08:00 from ATTENDANCE_APP")),
                auditEntriesOfNovember());
    }

    @Test
    void declaringHolidaysLeavesAnAuditEntryWithTheWorkCentersTheyApplyTo() {
        declareHoliday.declare(Holiday.forWorkCenter(LocalDate.of(2026, 11, 27), "Local holiday", "Head office"));
        declareHoliday.declare(Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Christmas"));
        assertEquals(List.of(
                        new AuditEntry(MONDAY_AT_8, AuditAction.HOLIDAY_DECLARED, "2026-11-27", "Local holiday for work center Head office"),
                        new AuditEntry(MONDAY_AT_8, AuditAction.HOLIDAY_DECLARED, "2026-12-25", "Christmas for every work center")),
                auditEntriesOfNovember());
    }

    @Test
    void justifyingIncidentsLeavesAnAuditEntryWithThePeriodAndTheReason() {
        DateRange mondayToWednesday = new DateRange(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 25));
        justifyIncidents.justify(Justification.ofIncidentType(OFFICE_WORKER, mondayToWednesday, IncidentType.ABSENCE, "Sick leave"));
        justifyIncidents.justify(Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(LocalDate.of(2026, 11, 27)), "Strike"));
        assertEquals(List.of(
                        new AuditEntry(MONDAY_AT_8, AuditAction.INCIDENTS_JUSTIFIED, "EMP-001", "ABSENCE from 2026-11-23 to 2026-11-25: Sick leave"),
                        new AuditEntry(MONDAY_AT_8, AuditAction.INCIDENTS_JUSTIFIED, "EMP-001", "Every incident from 2026-11-27 to 2026-11-27: Strike")),
                auditEntriesOfNovember());
    }

    @Test
    void rejectedOperationLeavesNoAuditEntry() {
        assertThrows(EmployeeAlreadyExistsException.class,
                () -> registerEmployee.register(new Employee(OFFICE_WORKER, "Someone else", "Head office")));
        assertEquals(List.of(), auditEntriesOfNovember());
    }

    @Test
    void auditEntriesAreListedInChronologicalOrder() {
        registerClockEvent.register(ClockEventRequest.atCurrentTime(OFFICE_WORKER, ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP));
        system.moveTimeTo(MONDAY_AT_8.plusHours(7));
        registerClockEvent.register(ClockEventRequest.atCurrentTime(OFFICE_WORKER, ClockEventType.CLOCK_OUT, ClockEventOrigin.ATTENDANCE_APP));
        assertEquals(List.of(MONDAY_AT_8, MONDAY_AT_8.plusHours(7)),
                auditEntriesOfNovember().stream().map(AuditEntry::recordedAt).toList());
    }
}
