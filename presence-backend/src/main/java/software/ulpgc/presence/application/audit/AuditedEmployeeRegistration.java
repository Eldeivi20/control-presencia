package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.RegisterEmployeeUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.employee.Employee;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedEmployeeRegistration implements RegisterEmployeeUseCase {
    private final RegisterEmployeeUseCase registration;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedEmployeeRegistration(RegisterEmployeeUseCase registration, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.registration = requirePresent(registration, "audited employee registration");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public Employee register(Employee employee) {
        Employee registered = registration.register(employee);
        auditTrail.record(new AuditEntry(
                timeProvider.now(),
                AuditAction.EMPLOYEE_REGISTERED,
                registered.id().value(),
                registered.displayName() + " in " + registered.workCenter()));
        return registered;
    }
}
