package software.ulpgc.presence.client.http;

import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;

import java.time.LocalDate;

record JustificationPayload(LocalDate from, LocalDate to, IncidentType incidentType, String reason) {
    static JustificationPayload of(Justification justification) {
        return new JustificationPayload(justification.from(), justification.to(), justification.incidentType(), justification.reason());
    }
}
