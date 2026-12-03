package software.ulpgc.presence.client.model;

import java.time.LocalTime;

public record Slot(LocalTime start, LocalTime end) {
}
