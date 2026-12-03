package software.ulpgc.presence.client;

public class BackendRejectedRequestException extends BackendException {
    private final int status;
    private final String errorCode;

    public BackendRejectedRequestException(int status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public int status() {
        return status;
    }

    public String errorCode() {
        return errorCode;
    }
}
