package software.ulpgc.presence.domain.exceptions;

public class OverlappingGuardsException extends InvalidScheduleException {
    public OverlappingGuardsException() {
        super("Guards of an on-call schedule must not overlap");
    }
}
