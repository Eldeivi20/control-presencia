package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.application.service.PersonnelFiles;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.IntStream;

public class InMemoryPresenceSystem {
    public static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    public static final EmployeeId WAITER = new EmployeeId("EMP-002");
    public static final EmployeeId NURSE = new EmployeeId("EMP-003");
    public static final EmployeeId DOCTOR = new EmployeeId("EMP-004");
    public static final EmployeeId NEWCOMER = new EmployeeId("EMP-005");
    public static final DateRange NOVEMBER = new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

    public final InMemoryEmployeeRepository employees = new InMemoryEmployeeRepository();
    public final InMemoryScheduleRepository schedules = new InMemoryScheduleRepository();
    public final InMemoryAssignmentRepository assignments = new InMemoryAssignmentRepository();
    public final InMemoryClockEventStore clockEvents = new InMemoryClockEventStore();
    public final InMemoryHolidayRepository holidays = new InMemoryHolidayRepository();
    public final InMemoryJustificationRepository justifications = new InMemoryJustificationRepository();
    public final InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();
    public final PersonnelFiles personnelFiles = new PersonnelFiles(employees, schedules, assignments, clockEvents, holidays, justifications);
    public final PresenceEvaluator evaluator = new PresenceEvaluator(PunctualityTolerance.ofMinutes(5));
    public final TimeProvider timeProvider = this::currentTime;

    private LocalDateTime currentTime;

    private InMemoryPresenceSystem(LocalDateTime currentTime) {
        this.currentTime = currentTime;
    }

    public static InMemoryPresenceSystem withNovemberExamplesAt(LocalDateTime currentTime) {
        InMemoryPresenceSystem system = new InMemoryPresenceSystem(currentTime);
        system.loadNovemberExamples();
        return system;
    }

    public LocalDateTime currentTime() {
        return currentTime;
    }

    public void moveTimeTo(LocalDateTime newTime) {
        currentTime = newTime;
    }

    public void recordClockings(EmployeeId employeeId, LocalDateTime... alternatingClockInsAndClockOuts) {
        IntStream.range(0, alternatingClockInsAndClockOuts.length)
                .mapToObj(index -> ClockEvent.of(
                        employeeId,
                        alternatingClockInsAndClockOuts[index],
                        index % 2 == 0 ? ClockEventType.CLOCK_IN : ClockEventType.CLOCK_OUT,
                        ClockEventOrigin.ATTENDANCE_APP))
                .forEach(clockEvents::append);
    }

    private void loadNovemberExamples() {
        employees.save(new Employee(OFFICE_WORKER, "Office worker A", "Head office"));
        employees.save(new Employee(WAITER, "Waiter B", "Restaurant"));
        employees.save(new Employee(NURSE, "Nurse C", "Hospital ward"));
        employees.save(new Employee(DOCTOR, "Doctor D", "Emergency department"));
        employees.save(new Employee(NEWCOMER, "Newcomer E", "Head office"));
        assignDuringNovember(OFFICE_WORKER, ExampleSchedules.officeFromEightToThree());
        assignDuringNovember(WAITER, ExampleSchedules.restaurantForLunchAndDinner());
        assignDuringNovember(NURSE, ExampleSchedules.hospitalRotatingShifts());
        assignDuringNovember(DOCTOR, ExampleSchedules.hospitalGuardsInNovember());
    }

    private void assignDuringNovember(EmployeeId employeeId, Schedule schedule) {
        schedules.save(schedule);
        assignments.save(new ScheduleAssignment(employeeId, schedule.id(), NOVEMBER));
    }
}
