package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.time.TimeSlot;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record SlotJson(String start, String end) {
    public static SlotJson from(TimeSlot slot) {
        return new SlotJson(slot.start().toString(), slot.end().toString());
    }

    public TimeSlot toTimeSlot() {
        return TimeSlot.between(HttpValues.time(start, "slot start"), HttpValues.time(end, "slot end"));
    }
}
