package software.ulpgc.presence.domain.exceptions;

public class OverlappingTimeSlotsException extends InvalidScheduleException {
    public OverlappingTimeSlotsException() {
        super("Daily time slots must not overlap each other nor the first time slot of the next day");
    }
}
