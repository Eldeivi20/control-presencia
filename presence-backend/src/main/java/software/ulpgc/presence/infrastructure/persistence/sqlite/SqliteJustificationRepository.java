package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.JustificationRepository;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SqliteJustificationRepository implements JustificationRepository {
    private final SqliteDatabase database;

    public SqliteJustificationRepository(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void save(Justification justification) {
        database.write(session -> session.execute(
                "INSERT INTO justifications (employee_id, start_date, end_date, incident_type, reason) VALUES (?, ?, ?, ?, ?)",
                justification.employeeId().value(),
                justification.period().start().toString(),
                justification.period().end().toString(),
                justification.incidentType().map(IncidentType::name).orElse(null),
                justification.reason()));
    }

    @Override
    public List<Justification> findByEmployee(EmployeeId employeeId) {
        return database.read(session -> session.query("""
                        SELECT employee_id, start_date, end_date, incident_type, reason FROM justifications
                        WHERE employee_id = ? ORDER BY start_date, id""",
                SqliteJustificationRepository::justificationFrom, employeeId.value()));
    }

    private static Justification justificationFrom(ResultSet row) throws SQLException {
        return new Justification(
                new EmployeeId(row.getString("employee_id")),
                new DateRange(LocalDate.parse(row.getString("start_date")), LocalDate.parse(row.getString("end_date"))),
                Optional.ofNullable(row.getString("incident_type")).map(IncidentType::valueOf),
                row.getString("reason"));
    }
}
