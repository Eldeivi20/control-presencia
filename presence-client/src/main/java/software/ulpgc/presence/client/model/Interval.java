package software.ulpgc.presence.client.model;

import java.time.LocalDateTime;

public record Interval(LocalDateTime start, LocalDateTime end) {
}
