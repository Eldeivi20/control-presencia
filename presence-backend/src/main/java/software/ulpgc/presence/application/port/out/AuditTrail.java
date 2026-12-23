package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.List;

public interface AuditTrail {
    void record(AuditEntry entry);

    List<AuditEntry> entriesIn(DateRange period);
}
