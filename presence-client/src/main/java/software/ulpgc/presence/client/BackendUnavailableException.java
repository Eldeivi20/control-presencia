package software.ulpgc.presence.client;

import java.net.URI;

public class BackendUnavailableException extends BackendException {
    public BackendUnavailableException(URI backend, Throwable cause) {
        super("The backend at " + backend + " cannot be reached", cause);
    }
}
