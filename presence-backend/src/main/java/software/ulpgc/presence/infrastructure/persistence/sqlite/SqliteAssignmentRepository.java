package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.AssignmentRepository;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SqliteAssignmentRepository implements AssignmentRepository {
    private final SqliteDatabase database;

    public SqliteAssignmentRepository(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void save(ScheduleAssignment assignment) {
        database.write(session -> session.execute("""
                        INSERT INTO schedule_assignments (employee_id, schedule_id, start_date, end_date) VALUES (?, ?, ?, ?)
                        ON CONFLICT (employee_id, start_date) DO UPDATE SET schedule_id = excluded.schedule_id, end_date = excluded.end_date""",
                assignment.employeeId().value(),
                assignment.scheduleId().value(),
                assignment.period().start().toString(),
                assignment.period().end().toString()));
    }

    @Override
    public List<ScheduleAssignment> findByEmployee(EmployeeId employeeId) {
        return database.read(session -> session.query(
                "SELECT employee_id, schedule_id, start_date, end_date FROM schedule_assignments WHERE employee_id = ? ORDER BY start_date",
                SqliteAssignmentRepository::assignmentFrom, employeeId.value()));
    }

    private static ScheduleAssignment assignmentFrom(ResultSet row) throws SQLException {
        return new ScheduleAssignment(
                new EmployeeId(row.getString("employee_id")),
                new ScheduleId(row.getString("schedule_id")),
                new DateRange(LocalDate.parse(row.getString("start_date")), LocalDate.parse(row.getString("end_date"))));
    }
}
