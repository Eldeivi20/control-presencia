package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteJustificationRepositoryTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final Justification SICK_LEAVE = Justification.ofIncidentType(
            OFFICE_WORKER, new DateRange(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 25)), IncidentType.ABSENCE, "Sick leave");
    private static final Justification STRIKE = Justification.ofEveryIncident(
            OFFICE_WORKER, DateRange.singleDay(LocalDate.of(2026, 11, 10)), "Strike");

    @TempDir
    Path temporaryFolder;

    private SqliteDatabase database;
    private SqliteJustificationRepository justifications;

    @BeforeEach
    void openRepositoryWithEmployees() {
        database = SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db"));
        SqliteEmployeeRepository employees = new SqliteEmployeeRepository(database);
        employees.save(new Employee(OFFICE_WORKER, "Office worker A", "Head office"));
        employees.save(new Employee(WAITER, "Waiter B", "Restaurant"));
        justifications = new SqliteJustificationRepository(database);
    }

    @Test
    void justificationsOfAnEmployeeAreListedInOrderOfStartWithTheirIncidentType() {
        justifications.save(SICK_LEAVE);
        justifications.save(STRIKE);
        justifications.save(Justification.ofEveryIncident(WAITER, DateRange.singleDay(LocalDate.of(2026, 11, 10)), "Strike"));
        assertEquals(List.of(STRIKE, SICK_LEAVE), justifications.findByEmployee(OFFICE_WORKER));
    }

    @Test
    void employeeWithoutJustificationsHasNone() {
        assertEquals(List.of(), justifications.findByEmployee(WAITER));
    }

    @Test
    void justificationOfAnUnknownEmployeeIsRejectedByTheDatabase() {
        assertThrows(PersistenceException.class, () -> justifications.save(
                Justification.ofEveryIncident(new EmployeeId("EMP-999"), DateRange.singleDay(LocalDate.of(2026, 11, 10)), "Strike")));
    }

    @Test
    void registeredJustificationsCannotBeModifiedNorDeleted() {
        justifications.save(SICK_LEAVE);
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("UPDATE justifications SET reason = 'Another reason'")));
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("DELETE FROM justifications")));
    }
}
