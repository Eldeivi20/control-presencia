package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.audit.AuditAction;
import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.application.port.out.AuditTrail;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteValues.dateTimeFrom;
import static software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteValues.sortableText;

public class SqliteAuditTrail implements AuditTrail {
    private final SqliteDatabase database;

    public SqliteAuditTrail(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void record(AuditEntry entry) {
        database.write(session -> session.execute(
                "INSERT INTO audit_trail (recorded_at, action, subject, detail) VALUES (?, ?, ?, ?)",
                sortableText(entry.recordedAt()), entry.action().name(), entry.subject(), entry.detail()));
    }

    @Override
    public List<AuditEntry> entriesIn(DateRange period) {
        return database.read(session -> session.query("""
                        SELECT recorded_at, action, subject, detail FROM audit_trail
                        WHERE recorded_at >= ? AND recorded_at < ? ORDER BY recorded_at, id""",
                SqliteAuditTrail::auditEntryFrom,
                sortableText(period.start().atStartOfDay()),
                sortableText(period.end().plusDays(1).atStartOfDay())));
    }

    private static AuditEntry auditEntryFrom(ResultSet row) throws SQLException {
        return new AuditEntry(
                dateTimeFrom(row.getString("recorded_at")),
                AuditAction.valueOf(row.getString("action")),
                row.getString("subject"),
                row.getString("detail"));
    }
}
