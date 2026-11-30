package software.ulpgc.presence.domain.exceptions;

public abstract class InvalidScheduleException extends DomainException {
    protected InvalidScheduleException(String message) {
        super(message);
    }
}
