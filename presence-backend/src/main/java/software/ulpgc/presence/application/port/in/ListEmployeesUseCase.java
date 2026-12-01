package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.employee.Employee;

import java.util.List;

public interface ListEmployeesUseCase {
    List<Employee> listEmployees();
}
