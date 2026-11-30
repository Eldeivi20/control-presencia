package software.ulpgc.presence.domain.exceptions;

public class OnCallScheduleWithoutGuardsException extends InvalidScheduleException {
    public OnCallScheduleWithoutGuardsException() {
        super("An on-call schedule needs at least one guard");
    }
}
