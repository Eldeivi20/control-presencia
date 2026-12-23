package software.ulpgc.presence.application.exceptions;

public class WorkCenterNotFoundException extends NotFoundException {
    public WorkCenterNotFoundException(String workCenter) {
        super("No employee works at work center " + workCenter);
    }
}
