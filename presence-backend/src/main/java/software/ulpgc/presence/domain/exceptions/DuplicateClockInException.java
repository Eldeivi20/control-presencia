package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDateTime;

public class DuplicateClockInException extends InvalidClockEventException {
    public DuplicateClockInException(EmployeeId employeeId, LocalDateTime clockedInSince) {
        super("Employee " + employeeId + " is already clocked in since " + clockedInSince);
    }
}
