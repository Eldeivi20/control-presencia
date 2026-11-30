package software.ulpgc.presence.domain.exceptions;

public class RotationWithoutShiftsException extends InvalidScheduleException {
    public RotationWithoutShiftsException() {
        super("A shift rotation needs at least one working shift");
    }
}
