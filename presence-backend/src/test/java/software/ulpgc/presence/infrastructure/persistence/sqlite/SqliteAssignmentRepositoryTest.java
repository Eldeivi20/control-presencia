package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteAssignmentRepositoryTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final ScheduleId OFFICE = new ScheduleId("office-continuous");
    private static final DateRange NOVEMBER = new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
    private static final DateRange DECEMBER = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

    @TempDir
    Path temporaryFolder;

    private SqliteAssignmentRepository assignments;

    @BeforeEach
    void openRepositoryWithEmployeesAndSchedule() {
        SqliteDatabase database = SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db"));
        SqliteEmployeeRepository employees = new SqliteEmployeeRepository(database);
        employees.save(new Employee(OFFICE_WORKER, "Office worker A", "Head office"));
        employees.save(new Employee(WAITER, "Waiter B", "Restaurant"));
        new SqliteScheduleRepository(database).save(ExampleSchedules.officeFromEightToThree());
        assignments = new SqliteAssignmentRepository(database);
    }

    @Test
    void assignmentsOfAnEmployeeAreListedInChronologicalOrder() {
        ScheduleAssignment december = new ScheduleAssignment(OFFICE_WORKER, OFFICE, DECEMBER);
        ScheduleAssignment november = new ScheduleAssignment(OFFICE_WORKER, OFFICE, NOVEMBER);
        assignments.save(december);
        assignments.save(november);
        assignments.save(new ScheduleAssignment(WAITER, OFFICE, NOVEMBER));
        assertEquals(List.of(november, december), assignments.findByEmployee(OFFICE_WORKER));
    }

    @Test
    void employeeWithoutAssignmentsHasNone() {
        assertEquals(List.of(), assignments.findByEmployee(WAITER));
    }

    @Test
    void assignmentOfAnUndefinedScheduleIsRejectedByTheDatabase() {
        assertThrows(PersistenceException.class,
                () -> assignments.save(new ScheduleAssignment(OFFICE_WORKER, new ScheduleId("missing"), NOVEMBER)));
    }
}
