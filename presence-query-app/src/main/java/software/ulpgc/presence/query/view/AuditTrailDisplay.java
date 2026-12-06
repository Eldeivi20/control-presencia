package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.AuditEntry;

import java.util.List;

public interface AuditTrailDisplay {
    void showAuditEntries(List<AuditEntry> entries);
}
