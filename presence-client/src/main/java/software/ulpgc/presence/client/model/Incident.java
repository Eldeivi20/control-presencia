package software.ulpgc.presence.client.model;

import java.time.LocalDate;

public record Incident(String employeeId, LocalDate date, IncidentType type, long deviationMinutes) {
}
