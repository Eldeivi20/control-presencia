package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.employee.Employee;

public interface RegisterEmployeeUseCase {
    Employee register(Employee employee);
}
