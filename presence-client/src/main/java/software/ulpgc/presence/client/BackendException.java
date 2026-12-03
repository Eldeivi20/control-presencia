package software.ulpgc.presence.client;

public abstract class BackendException extends RuntimeException {
    protected BackendException(String message) {
        super(message);
    }

    protected BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
