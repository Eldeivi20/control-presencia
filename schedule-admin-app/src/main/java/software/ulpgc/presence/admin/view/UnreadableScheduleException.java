package software.ulpgc.presence.admin.view;

public class UnreadableScheduleException extends RuntimeException {
    public UnreadableScheduleException(String explanation) {
        super(explanation);
    }
}
