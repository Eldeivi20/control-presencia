package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public class ClockOutWithoutClockInException extends InvalidClockEventException {
    public ClockOutWithoutClockInException(EmployeeId employeeId) {
        super("Employee " + employeeId + " cannot clock out without a previous clock in");
    }
}
