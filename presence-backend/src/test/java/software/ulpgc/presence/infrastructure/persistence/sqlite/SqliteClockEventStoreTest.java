package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteClockEventStoreTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final LocalDateTime MONDAY_AT_7_58 = LocalDateTime.of(2026, 11, 23, 7, 58);

    @TempDir
    Path temporaryFolder;

    private SqliteClockEventStore clockEvents;

    @BeforeEach
    void openStoreWithEmployees() {
        SqliteDatabase database = SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db"));
        SqliteEmployeeRepository employees = new SqliteEmployeeRepository(database);
        employees.save(new Employee(OFFICE_WORKER, "Office worker A", "Head office"));
        employees.save(new Employee(WAITER, "Waiter B", "Restaurant"));
        clockEvents = new SqliteClockEventStore(database);
    }

    @Test
    void storedClockEventKeepsItsIdentifierTimeTypeAndOrigin() {
        ClockEvent correction = ClockEvent.clockOut(OFFICE_WORKER, MONDAY_AT_7_58.plusHours(7).plusSeconds(12), ClockEventOrigin.MANUAL_CORRECTION);
        clockEvents.append(correction);
        assertEquals(List.of(correction), clockEvents.eventsOf(OFFICE_WORKER));
    }

    @Test
    void eventsOfAnEmployeeAreReturnedInChronologicalOrder() {
        ClockEvent clockOut = ClockEvent.clockOut(OFFICE_WORKER, MONDAY_AT_7_58.plusHours(7), ClockEventOrigin.MANUAL_CORRECTION);
        ClockEvent clockIn = ClockEvent.clockIn(OFFICE_WORKER, MONDAY_AT_7_58, ClockEventOrigin.ATTENDANCE_APP);
        clockEvents.append(clockOut);
        clockEvents.append(clockIn);
        assertEquals(List.of(clockIn, clockOut), clockEvents.eventsOf(OFFICE_WORKER));
    }

    @Test
    void eventsOfOtherEmployeesAreNotIncluded() {
        clockEvents.append(ClockEvent.clockIn(WAITER, MONDAY_AT_7_58, ClockEventOrigin.ATTENDANCE_APP));
        assertEquals(List.of(), clockEvents.eventsOf(OFFICE_WORKER));
    }
}
