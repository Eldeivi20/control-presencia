package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record AuditEntryJson(String recordedAt, String action, String subject, String detail) {
    public static AuditEntryJson from(AuditEntry entry) {
        return new AuditEntryJson(HttpValues.text(entry.recordedAt()), entry.action().name(), entry.subject(), entry.detail());
    }
}
