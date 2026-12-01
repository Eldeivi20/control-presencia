package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteDatabaseTest {
    private static final String INSERT_EMPLOYEE = "INSERT INTO employees (id, display_name, work_center) VALUES (?, ?, ?)";
    private static final String INSERT_CLOCK_EVENT = "INSERT INTO clock_events (id, employee_id, occurred_at, type, origin) VALUES (?, ?, ?, ?, ?)";

    @TempDir
    Path temporaryFolder;

    private SqliteDatabase database;

    @BeforeEach
    void openDatabase() {
        database = SqliteDatabase.openWithSchema(databaseFile());
    }

    private Path databaseFile() {
        return temporaryFolder.resolve("data").resolve("presence.db");
    }

    private void insertEmployeeAndClockIn() {
        database.write(session -> {
            session.execute(INSERT_EMPLOYEE, "EMP-001", "Office worker A", "Head office");
            session.execute(INSERT_CLOCK_EVENT, "event-1", "EMP-001", "2026-11-23T07:58:00", "CLOCK_IN", "ATTENDANCE_APP");
        });
    }

    private static int rowsIn(SqliteDatabase target, String table) {
        return target.read(session -> session.query("SELECT COUNT(*) AS total FROM " + table, row -> row.getInt("total"))).getFirst();
    }

    @Test
    void schemaCanBeCreatedAgainWithoutLosingData() {
        insertEmployeeAndClockIn();
        database.createSchemaIfMissing();
        assertEquals(1, rowsIn(database, "clock_events"));
    }

    @Test
    void dataIsStillThereAfterReopeningTheDatabaseFile() {
        insertEmployeeAndClockIn();
        SqliteDatabase reopened = SqliteDatabase.openWithSchema(databaseFile());
        assertEquals(1, rowsIn(reopened, "employees"));
        assertEquals(1, rowsIn(reopened, "clock_events"));
    }

    @Test
    void failedWriteLeavesNothingBehind() {
        assertThrows(PersistenceException.class, () -> database.write(session -> {
            session.execute(INSERT_EMPLOYEE, "EMP-001", "Office worker A", "Head office");
            session.execute(INSERT_EMPLOYEE, "EMP-001", "Duplicated id", "Head office");
        }));
        assertEquals(0, rowsIn(database, "employees"));
    }

    @Test
    void clockEventsCannotBeModifiedNorDeleted() {
        insertEmployeeAndClockIn();
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("UPDATE clock_events SET origin = 'MANUAL_CORRECTION'")));
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("DELETE FROM clock_events")));
        assertEquals(1, rowsIn(database, "clock_events"));
    }

    @Test
    void auditEntriesCannotBeModifiedNorDeleted() {
        database.write(session -> session.execute(
                "INSERT INTO audit_trail (recorded_at, action, subject, detail) VALUES (?, ?, ?, ?)",
                "2026-11-23T08:00:00", "EMPLOYEE_REGISTERED", "EMP-001", "Office worker A in Head office"));
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("UPDATE audit_trail SET detail = 'changed'")));
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("DELETE FROM audit_trail")));
        assertEquals(1, rowsIn(database, "audit_trail"));
    }

    @Test
    void clockEventOfAnUnknownEmployeeIsRejectedByTheForeignKey() {
        assertThrows(PersistenceException.class, () -> database.write(session -> session.execute(
                INSERT_CLOCK_EVENT, "event-1", "EMP-999", "2026-11-23T07:58:00", "CLOCK_IN", "ATTENDANCE_APP")));
    }
}
