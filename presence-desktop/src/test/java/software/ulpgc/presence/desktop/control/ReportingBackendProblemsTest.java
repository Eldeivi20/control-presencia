package software.ulpgc.presence.desktop.control;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.BackendUnavailableException;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportingBackendProblemsTest {
    private final RecordingScreen screen = new RecordingScreen();

    private void executeFailingWith(RuntimeException failure) {
        new ReportingBackendProblems(() -> {
            throw failure;
        }, screen).execute();
    }

    @Test
    void rejectedOperationIsExplainedInSpanish() {
        executeFailingWith(new BackendRejectedRequestException(422, "SCHEDULE_NOT_ASSIGNED", "Employee EMP-005 has no schedule assigned"));
        assertEquals(List.of("Esta persona no tiene ningún horario asignado."), screen.problems);
        assertEquals(Optional.empty(), screen.backendAvailable);
    }

    @Test
    void unknownRejectionShowsTheMessageOfTheBackend() {
        executeFailingWith(new BackendRejectedRequestException(500, "INTERNAL_ERROR", "Unexpected error"));
        assertEquals(List.of("El backend rechazó la operación: Unexpected error"), screen.problems);
    }

    @Test
    void unavailableBackendIsShownAsDisconnected() {
        executeFailingWith(new BackendUnavailableException(URI.create("http://localhost:7070/api"), new IOException("Connection refused")));
        assertEquals(Optional.of(false), screen.backendAvailable);
        assertEquals(List.of(SpanishTexts.UNAVAILABLE_BACKEND), screen.problems);
    }

    @Test
    void successfulCommandReportsNothing() {
        List<String> executed = new ArrayList<>();
        new ReportingBackendProblems(() -> executed.add("query"), screen).execute();
        assertEquals(List.of("query"), executed);
        assertEquals(List.of(), screen.problems);
        assertEquals(Optional.empty(), screen.backendAvailable);
    }
}
