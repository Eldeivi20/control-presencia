package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

public class OverlappingAssignmentException extends DomainException {
    public OverlappingAssignmentException(EmployeeId employeeId, DateRange period) {
        super("Employee " + employeeId + " already has a schedule assigned during part of " + period.start() + " - " + period.end());
    }
}
