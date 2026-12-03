package software.ulpgc.presence.client.contract;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.ScheduleType;
import software.ulpgc.presence.client.model.Slot;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdministrationGatewayContractTest {
    private static final LocalDate FIRST_OF_DECEMBER = LocalDate.of(2026, 12, 1);
    private static final LocalDate LAST_OF_DECEMBER = LocalDate.of(2026, 12, 31);

    @TempDir
    Path temporaryFolder;

    private RunningBackend backend;
    private AdministrationGateway administration;

    @BeforeEach
    void startBackend() {
        backend = RunningBackend.withInitialDataIn(temporaryFolder);
        administration = backend.gateway();
    }

    @AfterEach
    void stopBackend() {
        backend.close();
    }

    private static Slot hours(int startHour, int endHour) {
        return new Slot(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    @Test
    void registeredEmployeeComesBackUnchanged() {
        Employee shopAssistant = new Employee("EMP-010", "Dependienta de prueba", "Tienda");
        assertEquals(shopAssistant, administration.registerEmployee(shopAssistant));
        assertTrue(administration.employees().contains(shopAssistant));
    }

    @Test
    void everyScheduleTypeComesBackUnchangedFromTheBackend() {
        List.of(
                Schedule.continuous("shop-mornings", "Tienda: mañanas",
                        List.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY), hours(9, 14)),
                Schedule.split("bar", "Bar", List.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY),
                        List.of(hours(12, 16), hours(20, 0))),
                Schedule.rotatingShifts("ward-b", "Planta B", LocalDate.of(2026, 11, 2), List.of(
                        RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0)),
                        RotationDay.shift("Noche", LocalTime.of(23, 0), LocalTime.of(7, 0)),
                        RotationDay.restDay())),
                Schedule.onCall("icu-guards", "Guardias UCI", List.of(
                        new Guard(LocalDate.of(2026, 12, 5), LocalTime.of(8, 0), LocalTime.of(8, 0)),
                        new Guard(LocalDate.of(2026, 12, 9), LocalTime.of(15, 0), LocalTime.of(8, 0))))
        ).forEach(schedule -> assertEquals(schedule, administration.defineSchedule(schedule)));
    }

    @Test
    void schedulesOfTheInitialDataCoverTheFourTypes() {
        Set<ScheduleType> types = administration.schedules().stream().map(Schedule::type).collect(Collectors.toSet());
        assertEquals(Set.of(ScheduleType.values()), types);
    }

    @Test
    void splitScheduleWithASingleSlotIsRejectedByTheBackend() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> administration.defineSchedule(Schedule.split("bar", "Bar", List.of(MONDAY), List.of(hours(12, 16)))));
        assertEquals(400, rejection.status());
        assertEquals("SPLIT_SCHEDULE_NEEDS_TWO_SLOTS", rejection.errorCode());
    }

    @Test
    void scheduleIsAssignedAndListed() {
        Assignment assignment = administration.assignSchedule("EMP-005", "office-continuous", FIRST_OF_DECEMBER, LAST_OF_DECEMBER);
        assertEquals(new Assignment("EMP-005", "office-continuous", FIRST_OF_DECEMBER, LAST_OF_DECEMBER), assignment);
        assertEquals(List.of(assignment), administration.assignmentsOf("EMP-005"));
    }

    @Test
    void overlappingAssignmentIsRejected() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> administration.assignSchedule("EMP-001", "restaurant-split", FIRST_OF_DECEMBER, LAST_OF_DECEMBER));
        assertEquals(409, rejection.status());
        assertEquals("OVERLAPPING_ASSIGNMENT", rejection.errorCode());
    }
}
