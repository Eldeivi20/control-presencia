package software.ulpgc.presence.infrastructure.persistence.sqlite;

public class PersistenceException extends RuntimeException {
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
