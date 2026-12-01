package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.QueryIncidentsUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class QueryIncidentsService implements QueryIncidentsUseCase {
    private final PersonnelFiles personnelFiles;
    private final PresenceEvaluator evaluator;
    private final TimeProvider timeProvider;

    public QueryIncidentsService(PersonnelFiles personnelFiles, PresenceEvaluator evaluator, TimeProvider timeProvider) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.evaluator = requirePresent(evaluator, "presence evaluator");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public List<Incident> incidentsIn(DateRange period, Optional<IncidentType> type) {
        requirePresent(period, "queried period");
        requirePresent(type, "queried incident type");
        LocalDateTime now = timeProvider.now();
        return personnelFiles.all().stream()
                .flatMap(file -> file.scheduledAttendanceIn(period, evaluator, now).stream())
                .flatMap(day -> day.incidents().stream())
                .filter(incident -> type.map(wantedType -> wantedType == incident.type()).orElse(true))
                .sorted(Comparator.comparing(Incident::date).thenComparing(incident -> incident.employeeId().value()))
                .toList();
    }
}
