package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record IncidentJson(String employeeId, String date, String type, long deviationMinutes) {
    public static IncidentJson from(Incident incident) {
        return new IncidentJson(
                incident.employeeId().value(),
                incident.date().toString(),
                incident.type().name(),
                HttpValues.minutesOf(incident.deviation()));
    }
}
