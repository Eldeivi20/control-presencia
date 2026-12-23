package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;

public record JustificationJson(String employeeId, String from, String to, String incidentType, String reason) {
    public static JustificationJson from(Justification justification) {
        return new JustificationJson(
                justification.employeeId().value(),
                justification.period().start().toString(),
                justification.period().end().toString(),
                justification.incidentType().map(IncidentType::name).orElse(null),
                justification.reason());
    }
}
