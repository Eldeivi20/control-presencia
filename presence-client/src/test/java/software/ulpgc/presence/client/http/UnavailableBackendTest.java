package software.ulpgc.presence.client.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.BackendAddress;
import software.ulpgc.presence.client.BackendUnavailableException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UnavailableBackendTest {
    private final HttpPresenceGateway gateway = new HttpPresenceGateway(BackendAddress.of("http://localhost:1/api"));

    @Test
    void backendThatDoesNotAnswerIsReportedAsUnavailable() {
        assertFalse(gateway.isBackendAvailable());
    }

    @Test
    void requestToABackendThatDoesNotAnswerFailsAsUnavailable() {
        assertThrows(BackendUnavailableException.class, gateway::employees);
    }
}
