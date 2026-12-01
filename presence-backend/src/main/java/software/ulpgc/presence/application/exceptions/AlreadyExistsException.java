package software.ulpgc.presence.application.exceptions;

public abstract class AlreadyExistsException extends ApplicationException {
    protected AlreadyExistsException(String message) {
        super(message);
    }
}
