package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.application.port.in.QueryAuditTrailUseCase;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class QueryAuditTrailService implements QueryAuditTrailUseCase {
    private final AuditTrail auditTrail;

    public QueryAuditTrailService(AuditTrail auditTrail) {
        this.auditTrail = requirePresent(auditTrail, "audit trail");
    }

    @Override
    public List<AuditEntry> entriesIn(DateRange period) {
        return auditTrail.entriesIn(requirePresent(period, "queried period")).stream()
                .sorted(Comparator.comparing(AuditEntry::recordedAt))
                .toList();
    }
}
