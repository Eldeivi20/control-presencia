package software.ulpgc.presence.domain.exceptions;

public abstract class InvalidClockEventException extends DomainException {
    protected InvalidClockEventException(String message) {
        super(message);
    }
}
