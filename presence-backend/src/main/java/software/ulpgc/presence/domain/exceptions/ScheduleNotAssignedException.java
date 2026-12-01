package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public class ScheduleNotAssignedException extends DomainException {
    public ScheduleNotAssignedException(EmployeeId employeeId) {
        super("Employee " + employeeId + " has no schedule assigned");
    }
}
