package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public class ClockEventOfAnotherEmployeeException extends InvalidClockEventException {
    public ClockEventOfAnotherEmployeeException(EmployeeId timelineOwner, EmployeeId eventEmployee) {
        super("A clock event of " + eventEmployee + " cannot be part of the timeline of " + timelineOwner);
    }
}
