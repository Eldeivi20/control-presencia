package software.ulpgc.presence.application.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public class EmployeeNotFoundException extends NotFoundException {
    public EmployeeNotFoundException(EmployeeId employeeId) {
        super("Employee " + employeeId + " does not exist");
    }
}
