package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.Justification;

public interface JustifyIncidentsUseCase {
    Justification justify(Justification justification);
}
