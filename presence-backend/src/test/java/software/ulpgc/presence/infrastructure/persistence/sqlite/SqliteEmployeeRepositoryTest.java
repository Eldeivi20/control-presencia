package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteEmployeeRepositoryTest {
    private static final Employee OFFICE_WORKER = new Employee(new EmployeeId("EMP-001"), "Office worker A", "Head office");
    private static final Employee WAITER = new Employee(new EmployeeId("EMP-002"), "Waiter B", "Restaurant");

    @TempDir
    Path temporaryFolder;

    private SqliteEmployeeRepository employees;

    @BeforeEach
    void openRepository() {
        employees = new SqliteEmployeeRepository(SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db")));
    }

    @Test
    void unknownEmployeeIsNotFound() {
        assertEquals(Optional.empty(), employees.findById(new EmployeeId("EMP-999")));
    }

    @Test
    void savedEmployeeIsFoundById() {
        employees.save(OFFICE_WORKER);
        assertEquals(Optional.of(OFFICE_WORKER), employees.findById(OFFICE_WORKER.id()));
    }

    @Test
    void employeesAreListedById() {
        employees.save(WAITER);
        employees.save(OFFICE_WORKER);
        assertEquals(List.of(OFFICE_WORKER, WAITER), employees.findAll());
    }

    @Test
    void savingAnExistingEmployeeUpdatesIt() {
        employees.save(OFFICE_WORKER);
        Employee movedToAnotherCenter = new Employee(OFFICE_WORKER.id(), "Office worker A", "Branch office");
        employees.save(movedToAnotherCenter);
        assertEquals(List.of(movedToAnotherCenter), employees.findAll());
    }
}
