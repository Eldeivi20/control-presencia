package software.ulpgc.presence.application.audit;

import java.time.LocalDateTime;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record AuditEntry(LocalDateTime recordedAt, AuditAction action, String subject, String detail) {
    public AuditEntry {
        recordedAt = requirePresent(recordedAt, "audit entry instant");
        action = requirePresent(action, "audit action");
        subject = requireText(subject, "audit subject");
        detail = requireText(detail, "audit detail");
    }
}
