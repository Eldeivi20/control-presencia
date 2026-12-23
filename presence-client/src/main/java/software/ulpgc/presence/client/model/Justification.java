package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.util.Optional;

public record Justification(String employeeId, LocalDate from, LocalDate to, IncidentType incidentType, String reason) {
    public static Justification ofEveryIncident(String employeeId, LocalDate from, LocalDate to, String reason) {
        return new Justification(employeeId, from, to, null, reason);
    }

    public static Justification ofIncidentType(String employeeId, LocalDate from, LocalDate to, IncidentType incidentType, String reason) {
        return new Justification(employeeId, from, to, incidentType, reason);
    }

    public Optional<IncidentType> coveredIncidentType() {
        return Optional.ofNullable(incidentType);
    }
}
