package software.ulpgc.presence.domain.exceptions;

public class SplitScheduleNeedsTwoSlotsException extends InvalidScheduleException {
    public SplitScheduleNeedsTwoSlotsException(int slotCount) {
        super("A split schedule needs at least two daily time slots, but has " + slotCount);
    }
}
