package software.ulpgc.presence.domain.exceptions;

public class ContinuousScheduleNeedsOneSlotException extends InvalidScheduleException {
    public ContinuousScheduleNeedsOneSlotException(int slotCount) {
        super("A continuous schedule needs exactly one daily time slot, but has " + slotCount);
    }
}
