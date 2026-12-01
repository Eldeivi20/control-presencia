package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.util.ArrayList;
import java.util.List;

public class InMemoryAuditTrail implements AuditTrail {
    private final List<AuditEntry> entries = new ArrayList<>();

    @Override
    public void record(AuditEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<AuditEntry> entriesIn(DateRange period) {
        return entries.stream()
                .filter(entry -> period.contains(entry.recordedAt().toLocalDate()))
                .toList();
    }
}
