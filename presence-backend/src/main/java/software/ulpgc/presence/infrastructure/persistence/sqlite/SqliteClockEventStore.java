package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.ClockEventStore;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteValues.dateTimeFrom;
import static software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteValues.sortableText;

public class SqliteClockEventStore implements ClockEventStore {
    private final SqliteDatabase database;

    public SqliteClockEventStore(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void append(ClockEvent event) {
        database.write(session -> session.execute(
                "INSERT INTO clock_events (id, employee_id, occurred_at, type, origin) VALUES (?, ?, ?, ?, ?)",
                event.id().toString(),
                event.employeeId().value(),
                sortableText(event.occurredAt()),
                event.type().name(),
                event.origin().name()));
    }

    @Override
    public List<ClockEvent> eventsOf(EmployeeId employeeId) {
        return database.read(session -> session.query(
                "SELECT id, employee_id, occurred_at, type, origin FROM clock_events WHERE employee_id = ? ORDER BY occurred_at",
                SqliteClockEventStore::clockEventFrom, employeeId.value()));
    }

    private static ClockEvent clockEventFrom(ResultSet row) throws SQLException {
        return new ClockEvent(
                UUID.fromString(row.getString("id")),
                new EmployeeId(row.getString("employee_id")),
                dateTimeFrom(row.getString("occurred_at")),
                ClockEventType.valueOf(row.getString("type")),
                ClockEventOrigin.valueOf(row.getString("origin")));
    }
}
