package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.List;
import java.util.Optional;

public interface QueryIncidentsUseCase {
    List<Incident> incidentsIn(DateRange period, Optional<IncidentType> type);
}
