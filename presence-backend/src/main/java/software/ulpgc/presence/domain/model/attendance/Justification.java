package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record Justification(EmployeeId employeeId, DateRange period, Optional<IncidentType> incidentType, String reason) {
    public Justification {
        employeeId = requirePresent(employeeId, "justified employee id");
        period = requirePresent(period, "justified period");
        incidentType = requirePresent(incidentType, "justified incident type");
        reason = requireText(reason, "justification reason");
    }

    public static Justification ofEveryIncident(EmployeeId employeeId, DateRange period, String reason) {
        return new Justification(employeeId, period, Optional.empty(), reason);
    }

    public static Justification ofIncidentType(EmployeeId employeeId, DateRange period, IncidentType incidentType, String reason) {
        return new Justification(employeeId, period, Optional.of(requirePresent(incidentType, "justified incident type")), reason);
    }

    public boolean isOfEveryIncident() {
        return incidentType.isEmpty();
    }

    public boolean covers(Incident incident) {
        return employeeId.equals(incident.employeeId()) && period.contains(incident.date()) && coversType(incident.type());
    }

    public boolean overlaps(Justification other) {
        return employeeId.equals(other.employeeId)
                && period.overlaps(other.period)
                && (isOfEveryIncident() || other.isOfEveryIncident() || incidentType.equals(other.incidentType));
    }

    private boolean coversType(IncidentType type) {
        return incidentType.map(type::equals).orElse(true);
    }
}
