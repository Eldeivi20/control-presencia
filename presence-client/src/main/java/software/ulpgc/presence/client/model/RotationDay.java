package software.ulpgc.presence.client.model;

import java.time.LocalTime;

public record RotationDay(boolean rest, String name, LocalTime start, LocalTime end) {
    public static RotationDay shift(String name, LocalTime start, LocalTime end) {
        return new RotationDay(false, name, start, end);
    }

    public static RotationDay restDay() {
        return new RotationDay(true, null, null, null);
    }
}
