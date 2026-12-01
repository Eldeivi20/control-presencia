package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.application.port.in.RegisterClockEventUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedClockEventRegistration implements RegisterClockEventUseCase {
    private final RegisterClockEventUseCase registration;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedClockEventRegistration(RegisterClockEventUseCase registration, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.registration = requirePresent(registration, "audited clock event registration");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public ClockEvent register(ClockEventRequest request) {
        ClockEvent registered = registration.register(request);
        auditTrail.record(new AuditEntry(
                timeProvider.now(),
                AuditAction.CLOCK_EVENT_REGISTERED,
                registered.employeeId().value(),
                registered.type() + " at " + registered.occurredAt() + " from " + registered.origin()));
        return registered;
    }
}
