package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.DefineScheduleUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.schedule.Schedule;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedScheduleDefinition implements DefineScheduleUseCase {
    private final DefineScheduleUseCase definition;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedScheduleDefinition(DefineScheduleUseCase definition, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.definition = requirePresent(definition, "audited schedule definition");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public Schedule define(Schedule schedule) {
        Schedule defined = definition.define(schedule);
        auditTrail.record(new AuditEntry(timeProvider.now(), AuditAction.SCHEDULE_DEFINED, defined.id().value(), defined.name()));
        return defined;
    }
}
