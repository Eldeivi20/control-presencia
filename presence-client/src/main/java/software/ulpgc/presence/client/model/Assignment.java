package software.ulpgc.presence.client.model;

import java.time.LocalDate;

public record Assignment(String employeeId, String scheduleId, LocalDate from, LocalDate to) {
}
