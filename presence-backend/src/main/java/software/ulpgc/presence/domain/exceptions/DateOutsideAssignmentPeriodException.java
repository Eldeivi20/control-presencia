package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDate;

public class DateOutsideAssignmentPeriodException extends DomainException {
    public DateOutsideAssignmentPeriodException(EmployeeId employeeId, LocalDate date) {
        super("Date " + date + " is outside every schedule assignment period of employee " + employeeId);
    }
}
