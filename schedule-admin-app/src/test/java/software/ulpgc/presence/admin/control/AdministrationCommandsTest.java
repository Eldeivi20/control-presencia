package software.ulpgc.presence.admin.control;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.ScheduleDraft;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.ScheduleType;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.admin.control.FakeAdministrationGateway.CHRISTMAS;
import static software.ulpgc.presence.admin.control.FakeAdministrationGateway.MEDICAL_APPOINTMENT;
import static software.ulpgc.presence.admin.control.FakeAdministrationGateway.OFFICE;
import static software.ulpgc.presence.admin.control.FakeAdministrationGateway.OFFICE_ASSIGNMENT;
import static software.ulpgc.presence.admin.control.FakeAdministrationGateway.OFFICE_WORKER;

class AdministrationCommandsTest {
    private final FakeAdministrationGateway gateway = new FakeAdministrationGateway();
    private final RecordingScreen screen = new RecordingScreen();

    @Test
    void registeredEmployeeIsListedAndConfirmed() {
        new RegisterEmployeeCommand(gateway, screen, screen, screen).execute();
        assertEquals(List.of("register EMP-006", "employees"), gateway.requests);
        assertEquals(List.of(List.of(OFFICE_WORKER, screen.employeeToRegister)), screen.shown);
        assertEquals(List.of("Se ha dado de alta a EMP-006 · Dependienta de prueba."), screen.successes);
    }

    @Test
    void definedSchedulesAreLoaded() {
        new LoadSchedulesCommand(gateway, screen).execute();
        assertEquals(List.of(List.of(OFFICE)), screen.shown);
    }

    @Test
    void definedScheduleIsListedAndConfirmed() {
        new DefineScheduleCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of("define shop-split", "schedules"), gateway.requests);
        assertEquals(List.of(List.of(OFFICE, screen.scheduleDraft.toSchedule())), screen.shown);
        assertEquals(List.of("Se ha definido el horario «Tienda» con el código shop-split."), screen.successes);
    }

    @Test
    void unreadableScheduleIsExplainedWithoutCallingTheBackend() {
        screen.scheduleDraft = new ScheduleDraft(ScheduleType.CONTINUOUS, "shop", "Tienda", List.of(), "10-14", LocalDate.of(2026, 11, 2), "", "");
        new DefineScheduleCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of("No se entiende el tramo «10-14». Escribe cada tramo como 08:00-15:00 y sepáralos con comas."), screen.problems);
    }

    @Test
    void assignmentsOfTheSelectedEmployeeAreShownWithTheSchedules() {
        new ShowAssignmentsCommand(gateway, screen, screen).execute();
        assertEquals(List.of("assignments of EMP-001", "schedules"), gateway.requests);
        assertEquals(List.of(List.of(OFFICE_ASSIGNMENT), List.of(OFFICE)), screen.shown);
    }

    @Test
    void noAssignmentsAreRequestedWithoutASelectedEmployee() {
        screen.selectedEmployee = Optional.empty();
        new ShowAssignmentsCommand(gateway, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of(), screen.shown);
    }

    @Test
    void assignedScheduleIsListedAndConfirmed() {
        new AssignScheduleCommand(gateway, screen, screen, screen, screen).execute();
        Assignment secondHalfOfTheYear = new Assignment("EMP-001", "office-continuous", LocalDate.of(2027, 6, 1), LocalDate.of(2027, 12, 31));
        assertEquals(List.of("assign office-continuous to EMP-001 from 2027-06-01 to 2027-12-31", "assignments of EMP-001", "schedules"),
                gateway.requests);
        assertEquals(List.of(List.of(OFFICE_ASSIGNMENT, secondHalfOfTheYear), List.of(OFFICE)), screen.shown);
        assertEquals(List.of("Se ha asignado el horario office-continuous a EMP-001 del 01/06/2027 al 31/12/2027."), screen.successes);
    }

    @Test
    void assigningNeedsAnEmployeeAndASchedule() {
        screen.selectedSchedule = Optional.empty();
        new AssignScheduleCommand(gateway, screen, screen, screen, screen).execute();
        screen.selectedEmployee = Optional.empty();
        new AssignScheduleCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of(AdministrationTexts.NO_SCHEDULE_SELECTED, SpanishTexts.NO_EMPLOYEE_SELECTED), screen.problems);
    }

    @Test
    void declaredHolidaysAreLoaded() {
        new LoadHolidaysCommand(gateway, screen).execute();
        assertEquals(List.of(List.of(CHRISTMAS)), screen.shown);
    }

    @Test
    void declaredHolidayIsListedAndConfirmed() {
        new DeclareHolidayCommand(gateway, screen, screen, screen).execute();
        assertEquals(List.of("declare holiday on 2026-12-07", "holidays"), gateway.requests);
        assertEquals(List.of(List.of(CHRISTMAS, screen.holidayToDeclare)), screen.shown);
        assertEquals(List.of("Se ha declarado festivo el 07/12/2026 (Fiesta local) para el centro Oficina central."), screen.successes);
    }

    @Test
    void justificationsOfTheSelectedEmployeeAreShown() {
        new ShowJustificationsCommand(gateway, screen, screen).execute();
        assertEquals(List.of("justifications of EMP-001"), gateway.requests);
        assertEquals(List.of(List.of(MEDICAL_APPOINTMENT)), screen.shown);
    }

    @Test
    void noJustificationsAreRequestedWithoutASelectedEmployee() {
        screen.selectedEmployee = Optional.empty();
        new ShowJustificationsCommand(gateway, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
    }

    @Test
    void justifiedIncidentsAreListedAndConfirmed() {
        screen.selectedPeriod = new DateRange(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20));
        new JustifyIncidentsCommand(gateway, screen, screen, screen, screen).execute();
        Justification strike = Justification.ofEveryIncident("EMP-001", LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20), "Huelga");
        assertEquals(List.of("justify EMP-001 from 2026-11-20 to 2026-11-20", "justifications of EMP-001"), gateway.requests);
        assertEquals(List.of(List.of(MEDICAL_APPOINTMENT, strike)), screen.shown);
        assertEquals(List.of("Se ha registrado la justificación de EMP-001 del 20/11/2026 al 20/11/2026 (Todas las incidencias)."), screen.successes);
    }

    @Test
    void justifyingKeepsTheSelectedIncidentType() {
        screen.selectedIncidentType = Optional.of(IncidentType.LATE_ARRIVAL);
        new JustifyIncidentsCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of("Se ha registrado la justificación de EMP-001 del 01/06/2027 al 31/12/2027 (Retraso)."), screen.successes);
    }

    @Test
    void justifyingNeedsAnEmployee() {
        screen.selectedEmployee = Optional.empty();
        new JustifyIncidentsCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of(SpanishTexts.NO_EMPLOYEE_SELECTED), screen.problems);
    }
}
