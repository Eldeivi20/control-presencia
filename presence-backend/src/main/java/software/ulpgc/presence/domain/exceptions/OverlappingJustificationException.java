package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.attendance.Justification;

public class OverlappingJustificationException extends DomainException {
    public OverlappingJustificationException(Justification justification) {
        super("Employee " + justification.employeeId() + " already has a justification for those incidents during part of "
                + justification.period().start() + " - " + justification.period().end());
    }
}
