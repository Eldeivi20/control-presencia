package software.ulpgc.presence.application.audit;

import software.ulpgc.presence.application.port.in.DeclareHolidayUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AuditedHolidayDeclaration implements DeclareHolidayUseCase {
    private final DeclareHolidayUseCase declaration;
    private final AuditTrail auditTrail;
    private final TimeProvider timeProvider;

    public AuditedHolidayDeclaration(DeclareHolidayUseCase declaration, AuditTrail auditTrail, TimeProvider timeProvider) {
        this.declaration = requirePresent(declaration, "audited holiday declaration");
        this.auditTrail = requirePresent(auditTrail, "audit trail");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public Holiday declare(Holiday holiday) {
        Holiday declared = declaration.declare(holiday);
        auditTrail.record(new AuditEntry(
                timeProvider.now(),
                AuditAction.HOLIDAY_DECLARED,
                declared.date().toString(),
                declared.name() + " for " + declared.workCenter().map(center -> "work center " + center).orElse("every work center")));
        return declared;
    }
}
