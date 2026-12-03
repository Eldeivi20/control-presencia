package software.ulpgc.presence.client.contract;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.client.model.ClockEventOrigin.ATTENDANCE_APP;
import static software.ulpgc.presence.client.model.ClockEventOrigin.MANUAL_CORRECTION;
import static software.ulpgc.presence.client.model.ClockEventType.CLOCK_IN;

class AttendanceGatewayContractTest {
    private static final LocalDate WEDNESDAY = RunningBackend.WEDNESDAY_AT_10.toLocalDate();

    @TempDir
    Path temporaryFolder;

    private RunningBackend backend;
    private AttendanceGateway attendance;

    @BeforeEach
    void startBackend() {
        backend = RunningBackend.withInitialDataIn(temporaryFolder);
        attendance = backend.gateway();
    }

    @AfterEach
    void stopBackend() {
        backend.close();
    }

    @Test
    void runningBackendIsReportedAsAvailable() {
        assertTrue(attendance.isBackendAvailable());
    }

    @Test
    void employeesAreReadFromTheBackend() {
        assertEquals(new Employee("EMP-001", "Oficinista de prueba", "Oficina central"), attendance.employees().getFirst());
    }

    @Test
    void clockInIsRegisteredAtTheTimeOfTheBackendWithTheOriginOfTheApp() {
        ClockEvent clockIn = attendance.clock("EMP-001", CLOCK_IN, ATTENDANCE_APP);
        assertEquals(WEDNESDAY.atTime(10, 0), clockIn.occurredAt());
        assertEquals(ATTENDANCE_APP, clockIn.origin());
    }

    @Test
    void currentPresenceShowsTheOpenClockInAndTheLateArrival() {
        attendance.clock("EMP-001", CLOCK_IN, ATTENDANCE_APP);
        CurrentPresence presence = attendance.currentPresenceOf("EMP-001");
        assertEquals(Optional.of(WEDNESDAY.atTime(10, 0)), presence.openClockIn());
        DailyAttendance workday = presence.workday().orElseThrow();
        assertEquals(DailyStatus.PRESENT, workday.status());
        assertEquals(List.of(new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 120)), workday.incidents());
    }

    @Test
    void correctionIsRegisteredAtTheGivenTime() {
        ClockEvent correction = attendance.clockAt("EMP-001", CLOCK_IN, MANUAL_CORRECTION, WEDNESDAY.atTime(7, 58));
        assertEquals(WEDNESDAY.atTime(7, 58), correction.occurredAt());
        assertEquals(MANUAL_CORRECTION, correction.origin());
    }

    @Test
    void duplicateClockInIsRejectedWithItsErrorCode() {
        attendance.clock("EMP-001", CLOCK_IN, ATTENDANCE_APP);
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> attendance.clock("EMP-001", CLOCK_IN, ATTENDANCE_APP));
        assertEquals(409, rejection.status());
        assertEquals("DUPLICATE_CLOCK_IN", rejection.errorCode());
    }

    @Test
    void employeeWithoutScheduleCannotClockIn() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> attendance.clock("EMP-005", CLOCK_IN, ATTENDANCE_APP));
        assertEquals(422, rejection.status());
        assertEquals("SCHEDULE_NOT_ASSIGNED", rejection.errorCode());
    }

    @Test
    void presenceOfAnUnknownEmployeeIsNotFound() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> attendance.currentPresenceOf("EMP-999"));
        assertEquals(404, rejection.status());
        assertEquals("EMPLOYEE_NOT_FOUND", rejection.errorCode());
    }
}
