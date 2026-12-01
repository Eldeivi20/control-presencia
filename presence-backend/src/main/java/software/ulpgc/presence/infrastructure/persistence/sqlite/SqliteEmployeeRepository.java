package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.EmployeeRepository;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SqliteEmployeeRepository implements EmployeeRepository {
    private static final String SELECT_EMPLOYEES = "SELECT id, display_name, work_center FROM employees";

    private final SqliteDatabase database;

    public SqliteEmployeeRepository(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void save(Employee employee) {
        database.write(session -> session.execute("""
                        INSERT INTO employees (id, display_name, work_center) VALUES (?, ?, ?)
                        ON CONFLICT (id) DO UPDATE SET display_name = excluded.display_name, work_center = excluded.work_center""",
                employee.id().value(), employee.displayName(), employee.workCenter()));
    }

    @Override
    public Optional<Employee> findById(EmployeeId employeeId) {
        return database.read(session -> session.query(SELECT_EMPLOYEES + " WHERE id = ?", SqliteEmployeeRepository::employeeFrom, employeeId.value()))
                .stream()
                .findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return database.read(session -> session.query(SELECT_EMPLOYEES + " ORDER BY id", SqliteEmployeeRepository::employeeFrom));
    }

    private static Employee employeeFrom(ResultSet row) throws SQLException {
        return new Employee(new EmployeeId(row.getString("id")), row.getString("display_name"), row.getString("work_center"));
    }
}
