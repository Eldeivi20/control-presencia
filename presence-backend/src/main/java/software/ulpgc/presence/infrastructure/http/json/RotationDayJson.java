package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.schedule.RestDay;
import software.ulpgc.presence.domain.model.schedule.RotationDay;
import software.ulpgc.presence.domain.model.schedule.Shift;

public record RotationDayJson(boolean rest, String name, String start, String end) {
    public static RotationDayJson from(RotationDay day) {
        return switch (day) {
            case Shift shift -> new RotationDayJson(false, shift.name(), shift.slot().start().toString(), shift.slot().end().toString());
            case RestDay _ -> new RotationDayJson(true, null, null, null);
        };
    }

    public RotationDay toRotationDay() {
        return rest ? new RestDay() : new Shift(name, new SlotJson(start, end).toTimeSlot());
    }
}
