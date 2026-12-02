package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.schedule.Guard;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record GuardJson(String date, String start, String end) {
    public static GuardJson from(Guard guard) {
        return new GuardJson(guard.date().toString(), guard.slot().start().toString(), guard.slot().end().toString());
    }

    public Guard toGuard() {
        return new Guard(HttpValues.date(date, "guard date"), new SlotJson(start, end).toTimeSlot());
    }
}
