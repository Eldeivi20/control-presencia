package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.util.Optional;

public record JustificationRequestJson(String from, String to, String incidentType, String reason) {
    public Justification toJustificationOf(EmployeeId employeeId) {
        return new Justification(
                employeeId,
                new DateRange(HttpValues.date(from, "from"), HttpValues.date(to, "to")),
                Optional.ofNullable(incidentType).map(type -> HttpValues.enumValue(IncidentType.class, type, "incidentType")),
                reason);
    }
}
