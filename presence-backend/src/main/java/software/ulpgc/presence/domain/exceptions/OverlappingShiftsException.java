package software.ulpgc.presence.domain.exceptions;

public class OverlappingShiftsException extends InvalidScheduleException {
    public OverlappingShiftsException() {
        super("Shifts on consecutive days of a rotation must not overlap");
    }
}
