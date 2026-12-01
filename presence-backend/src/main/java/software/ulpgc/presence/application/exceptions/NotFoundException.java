package software.ulpgc.presence.application.exceptions;

public abstract class NotFoundException extends ApplicationException {
    protected NotFoundException(String message) {
        super(message);
    }
}
