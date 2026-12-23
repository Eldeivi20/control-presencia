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
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;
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
    private static final LocalDate TUESDAY_17 = LocalDate.of(2026, 11, 17);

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

    @Test
    void holidaysOfEveryWorkCenterAndOfASingleOneComeBackUnchanged() {
        Holiday christmasEve = Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 24), "Nochebuena");
        Holiday restaurantClosure = Holiday.forWorkCenter(LocalDate.of(2026, 12, 7), "Cierre por reformas", "Restaurante");
        assertEquals(christmasEve, administration.declareHoliday(christmasEve));
        assertEquals(restaurantClosure, administration.declareHoliday(restaurantClosure));
        assertTrue(administration.holidays().containsAll(List.of(christmasEve, restaurantClosure)));
    }

    @Test
    void holidaysOfTheInitialDataIncludeTheNationalAndTheLocalOnes() {
        List<Holiday> holidays = administration.holidays();
        assertTrue(holidays.contains(Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Natividad del Señor")));
        assertTrue(holidays.contains(Holiday.forWorkCenter(LocalDate.of(2027, 6, 24), "Fiesta local", "Oficina central")));
    }

    @Test
    void holidayOnTheDayOfAnotherOneIsRejected() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> administration.declareHoliday(Holiday.forWorkCenter(LocalDate.of(2026, 12, 25), "Navidad", "Restaurante")));
        assertEquals(409, rejection.status());
        assertEquals("HOLIDAY_ALREADY_DECLARED", rejection.errorCode());
    }

    @Test
    void justificationOfEveryIncidentComesBackUnchangedAndIsListed() {
        Justification sickLeave = Justification.ofEveryIncident("EMP-002", TUESDAY_17.minusDays(1), TUESDAY_17, "Baja médica");
        assertEquals(sickLeave, administration.justifyIncidents(sickLeave));
        assertTrue(administration.justificationsOf("EMP-002").contains(sickLeave));
    }

    @Test
    void justificationOfTheInitialDataIsListedWithItsIncidentType() {
        assertEquals(List.of(Justification.ofIncidentType("EMP-001", TUESDAY_17, TUESDAY_17, IncidentType.ABSENCE, "Cita médica")),
                administration.justificationsOf("EMP-001"));
    }

    @Test
    void incidentsThatAreAlreadyJustifiedAreRejected() {
        BackendRejectedRequestException rejection = assertThrows(BackendRejectedRequestException.class,
                () -> administration.justifyIncidents(Justification.ofEveryIncident("EMP-001", TUESDAY_17, TUESDAY_17, "Asuntos propios")));
        assertEquals(409, rejection.status());
        assertEquals("OVERLAPPING_JUSTIFICATION", rejection.errorCode());
    }
}
