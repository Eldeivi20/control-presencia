package software.ulpgc.presence.application.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public class EmployeeAlreadyExistsException extends AlreadyExistsException {
    public EmployeeAlreadyExistsException(EmployeeId employeeId) {
        super("Employee " + employeeId + " is already registered");
    }
}
