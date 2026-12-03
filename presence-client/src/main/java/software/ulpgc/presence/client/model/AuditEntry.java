package software.ulpgc.presence.client.model;

import java.time.LocalDateTime;

public record AuditEntry(LocalDateTime recordedAt, String action, String subject, String detail) {
}
