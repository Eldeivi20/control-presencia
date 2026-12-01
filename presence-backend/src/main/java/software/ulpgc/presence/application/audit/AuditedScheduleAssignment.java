package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.AssignScheduleUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedScheduleAssignment implements AssignScheduleUseCase {
    private final AssignScheduleUseCase assignment;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedScheduleAssignment(AssignScheduleUseCase assignment, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.assignment = requirePresent(assignment, "audited schedule assignment");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public ScheduleAssignment assign(ScheduleAssignment newAssignment) {
        ScheduleAssignment assigned = assignment.assign(newAssignment);
        auditTrail.record(new AuditEntry(
                timeProvider.now(),
                AuditAction.SCHEDULE_ASSIGNED,
                assigned.employeeId().value(),
                "Schedule " + assigned.scheduleId() + " from " + assigned.period().start() + " to " + assigned.period().end()));
        return assigned;
    }
}
