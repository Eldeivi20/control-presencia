package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Guard(LocalDate date, LocalTime start, LocalTime end) {
}
