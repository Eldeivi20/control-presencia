package software.ulpgc.presence.attendance.control;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.attendance.view.Correction;
import software.ulpgc.presence.attendance.view.CorrectionForm;
import software.ulpgc.presence.attendance.view.SpanishTexts;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.BackendUnavailableException;
import software.ulpgc.presence.client.model.ClockEvent;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.presence.attendance.control.FakeAttendanceGateway.NOW;
import static software.ulpgc.presence.attendance.control.FakeAttendanceGateway.OFFICE_WORKER;
import static software.ulpgc.presence.client.model.ClockEventOrigin.ATTENDANCE_APP;
import static software.ulpgc.presence.client.model.ClockEventOrigin.MANUAL_CORRECTION;
import static software.ulpgc.presence.client.model.ClockEventType.CLOCK_IN;
import static software.ulpgc.presence.client.model.ClockEventType.CLOCK_OUT;

class AttendanceCommandsTest {
    private static final LocalDateTime SEVEN_FIFTY_EIGHT = LocalDateTime.of(2026, 11, 25, 7, 58);

    private final FakeAttendanceGateway gateway = new FakeAttendanceGateway();
    private final RecordingScreen screen = new RecordingScreen();

    private Command reportingProblemsOf(Command command) {
        return new ReportingBackendProblems(command, screen);
    }

    @Test
    void loadingEmployeesShowsThemOnTheScreen() {
        new LoadEmployeesCommand(gateway, screen).execute();
        assertEquals(List.of(OFFICE_WORKER), screen.employees);
    }

    @Test
    void clockInIsRegisteredFromTheAttendanceAppAndConfirmed() {
        new ClockCommand(gateway, screen, screen, CLOCK_IN).execute();
        assertEquals(List.of(new ClockEvent("event-1", "EMP-001", NOW, CLOCK_IN, ATTENDANCE_APP)), gateway.registered);
        assertEquals(List.of("Entrada registrada el 25/11/2026 a las 10:00"), screen.successes);
        assertTrue(screen.presence.orElseThrow().clockedIn());
    }

    @Test
    void clockOutIsRegisteredAsAnExit() {
        new ClockCommand(gateway, screen, screen, CLOCK_OUT).execute();
        assertEquals(CLOCK_OUT, gateway.registered.getFirst().type());
        assertEquals(List.of("Salida registrada el 25/11/2026 a las 10:00"), screen.successes);
    }

    @Test
    void clockingWithoutASelectedEmployeeRegistersNothing() {
        screen.selectedEmployee = Optional.empty();
        new ClockCommand(gateway, screen, screen, CLOCK_IN).execute();
        assertEquals(List.of(), gateway.registered);
        assertEquals(List.of(SpanishTexts.NO_EMPLOYEE_SELECTED), screen.problems);
    }

    @Test
    void correctionIsRegisteredAsAManualCorrectionAtTheGivenTime() {
        CorrectionForm clockInAtSevenFiftyEight = () -> Optional.of(new Correction(CLOCK_IN, SEVEN_FIFTY_EIGHT));
        new RegisterCorrectionCommand(gateway, screen, clockInAtSevenFiftyEight, screen).execute();
        assertEquals(List.of(new ClockEvent("event-1", "EMP-001", SEVEN_FIFTY_EIGHT, CLOCK_IN, MANUAL_CORRECTION)), gateway.registered);
        assertEquals(List.of("Entrada registrada el 25/11/2026 a las 07:58 como corrección"), screen.successes);
    }

    @Test
    void cancelledCorrectionRegistersNothing() {
        new RegisterCorrectionCommand(gateway, screen, Optional::empty, screen).execute();
        assertEquals(List.of(), gateway.registered);
        assertEquals(List.of(), screen.problems);
    }

    @Test
    void refreshLoadsTheEmployeesWhenNoneIsSelected() {
        screen.selectedEmployee = Optional.empty();
        List<String> executed = new ArrayList<>();
        new RefreshCommand(screen, () -> executed.add("load employees"), () -> executed.add("show presence")).execute();
        assertEquals(List.of("load employees"), executed);
    }

    @Test
    void refreshShowsThePresenceOfTheSelectedEmployee() {
        List<String> executed = new ArrayList<>();
        new RefreshCommand(screen, () -> executed.add("load employees"), () -> executed.add("show presence")).execute();
        assertEquals(List.of("show presence"), executed);
    }

    @Test
    void rejectedOperationIsExplainedInSpanish() {
        gateway.failWith(new BackendRejectedRequestException(409, "DUPLICATE_CLOCK_IN", "Employee EMP-001 is already clocked in"));
        reportingProblemsOf(new ClockCommand(gateway, screen, screen, CLOCK_IN)).execute();
        assertEquals(List.of("Ya hay una entrada abierta: ficha antes la salida."), screen.problems);
    }

    @Test
    void unknownRejectionShowsTheMessageOfTheBackend() {
        gateway.failWith(new BackendRejectedRequestException(500, "INTERNAL_ERROR", "Unexpected error"));
        reportingProblemsOf(new ClockCommand(gateway, screen, screen, CLOCK_IN)).execute();
        assertEquals(List.of("El backend rechazó la operación: Unexpected error"), screen.problems);
    }

    @Test
    void unavailableBackendIsShownAsDisconnected() {
        gateway.failWith(new BackendUnavailableException(URI.create("http://localhost:7070/api"), new IOException("Connection refused")));
        reportingProblemsOf(new LoadEmployeesCommand(gateway, screen)).execute();
        assertEquals(Optional.of(false), screen.backendAvailable);
        assertEquals(List.of(SpanishTexts.UNAVAILABLE_BACKEND), screen.problems);
    }
}
