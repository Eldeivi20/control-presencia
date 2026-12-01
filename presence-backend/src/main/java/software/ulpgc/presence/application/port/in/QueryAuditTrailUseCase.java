package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.List;

public interface QueryAuditTrailUseCase {
    List<AuditEntry> entriesIn(DateRange period);
}
