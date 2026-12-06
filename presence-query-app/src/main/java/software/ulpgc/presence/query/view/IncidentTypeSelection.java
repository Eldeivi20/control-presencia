package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.IncidentType;

import java.util.Optional;

public interface IncidentTypeSelection {
    Optional<IncidentType> selectedIncidentType();
}
