package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeAlreadyExistsException;
import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.exceptions.ScheduleAlreadyExistsException;
import software.ulpgc.presence.application.exceptions.ScheduleNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.domain.exceptions.OverlappingAssignmentException;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.Schedule;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NOVEMBER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class AdministrationUseCasesTest {
    private static final EmployeeId SHOP_ASSISTANT = new EmployeeId("EMP-006");
    private static final ScheduleId OFFICE_SCHEDULE = new ScheduleId("office-continuous");
    private static final ScheduleId RESTAURANT_SCHEDULE = new ScheduleId("restaurant-split");
    private static final DateRange DECEMBER = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(LocalDateTime.of(2026, 11, 23, 10, 0));
    private final AssignScheduleService assignSchedule = new AssignScheduleService(system.personnelFiles, system.assignments);
    private final ListAssignmentsService listAssignments = new ListAssignmentsService(system.personnelFiles);

    @Test
    void registeredEmployeeAppearsInTheListSortedById() {
        new RegisterEmployeeService(system.employees).register(new Employee(SHOP_ASSISTANT, "Shop assistant F", "Shop"));
        List<String> employeeIds = new ListEmployeesService(system.employees).listEmployees().stream()
                .map(employee -> employee.id().value())
                .toList();
        assertEquals(List.of("EMP-001", "EMP-002", "EMP-003", "EMP-004", "EMP-005", "EMP-006"), employeeIds);
    }

    @Test
    void registeringAnExistingEmployeeIdIsRejected() {
        assertThrows(EmployeeAlreadyExistsException.class,
                () -> new RegisterEmployeeService(system.employees).register(new Employee(OFFICE_WORKER, "Someone else", "Head office")));
    }

    @Test
    void definedScheduleAppearsInTheList() {
        Schedule shop = SplitSchedule.of(new ScheduleId("shop-split"), "Shop", WorkingDays.mondayToFriday(), List.of(hours(10, 14), hours(17, 20)));
        new DefineScheduleService(system.schedules).define(shop);
        assertTrue(new ListSchedulesService(system.schedules).listSchedules().contains(shop));
    }

    @Test
    void definingAnExistingScheduleIdIsRejected() {
        assertThrows(ScheduleAlreadyExistsException.class,
                () -> new DefineScheduleService(system.schedules).define(ExampleSchedules.officeFromEightToThree()));
    }

    @Test
    void scheduleIsAssignedToAnEmployeeDuringAPeriod() {
        ScheduleAssignment assignment = new ScheduleAssignment(NEWCOMER, OFFICE_SCHEDULE, NOVEMBER);
        assignSchedule.assign(assignment);
        assertEquals(List.of(assignment), listAssignments.assignmentsOf(NEWCOMER));
    }

    @Test
    void consecutiveAssignmentsAreKeptInChronologicalOrder() {
        ScheduleAssignment december = new ScheduleAssignment(OFFICE_WORKER, RESTAURANT_SCHEDULE, DECEMBER);
        assignSchedule.assign(december);
        assertEquals(List.of(new ScheduleAssignment(OFFICE_WORKER, OFFICE_SCHEDULE, NOVEMBER), december),
                listAssignments.assignmentsOf(OFFICE_WORKER));
    }

    @Test
    void assigningToAnUnknownEmployeeIsRejected() {
        assertThrows(EmployeeNotFoundException.class,
                () -> assignSchedule.assign(new ScheduleAssignment(new EmployeeId("EMP-999"), OFFICE_SCHEDULE, NOVEMBER)));
    }

    @Test
    void assigningAnUnknownScheduleIsRejected() {
        assertThrows(ScheduleNotFoundException.class,
                () -> assignSchedule.assign(new ScheduleAssignment(NEWCOMER, new ScheduleId("missing"), NOVEMBER)));
    }

    @Test
    void assigningAPeriodThatOverlapsAnotherAssignmentIsRejected() {
        DateRange secondHalfOfNovember = new DateRange(LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 30));
        assertThrows(OverlappingAssignmentException.class,
                () -> assignSchedule.assign(new ScheduleAssignment(OFFICE_WORKER, RESTAURANT_SCHEDULE, secondHalfOfNovember)));
    }

    @Test
    void listingAssignmentsOfAnUnknownEmployeeIsRejected() {
        assertThrows(EmployeeNotFoundException.class, () -> listAssignments.assignmentsOf(new EmployeeId("EMP-999")));
    }
}
