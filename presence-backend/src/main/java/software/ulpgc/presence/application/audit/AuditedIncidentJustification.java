package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.JustifyIncidentsUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedIncidentJustification implements JustifyIncidentsUseCase {
    private final JustifyIncidentsUseCase justification;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedIncidentJustification(JustifyIncidentsUseCase justification, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.justification = requirePresent(justification, "audited incident justification");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public Justification justify(Justification newJustification) {
        Justification justified = justification.justify(newJustification);
        auditTrail.record(new AuditEntry(
                timeProvider.now(),
                AuditAction.INCIDENTS_JUSTIFIED,
                justified.employeeId().value(),
                justified.incidentType().map(IncidentType::name).orElse("Every incident")
                        + " from " + justified.period().start() + " to " + justified.period().end() + ": " + justified.reason()));
        return justified;
    }
}
