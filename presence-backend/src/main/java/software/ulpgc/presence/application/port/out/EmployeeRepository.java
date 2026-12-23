package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {
    void save(Employee employee);

    Optional<Employee> findById(EmployeeId employeeId);

    List<Employee> findAll();
}
