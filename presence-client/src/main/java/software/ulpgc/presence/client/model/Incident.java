package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.util.Optional;

public record Incident(String employeeId, LocalDate date, IncidentType type, long deviationMinutes, String justification) {
    public Incident(String employeeId, LocalDate date, IncidentType type, long deviationMinutes) {
        this(employeeId, date, type, deviationMinutes, null);
    }

    public Incident justifiedBecause(String reason) {
        return new Incident(employeeId, date, type, deviationMinutes, reason);
    }

    public Optional<String> justificationReason() {
        return Optional.ofNullable(justification);
    }

    public boolean isJustified() {
        return justification != null;
    }
}
