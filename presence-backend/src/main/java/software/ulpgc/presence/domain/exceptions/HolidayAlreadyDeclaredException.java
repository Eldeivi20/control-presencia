package software.ulpgc.presence.domain.exceptions;

import software.ulpgc.presence.domain.model.calendar.Holiday;

public class HolidayAlreadyDeclaredException extends DomainException {
    public HolidayAlreadyDeclaredException(Holiday holiday) {
        super("Holiday '" + holiday.name() + "' coincides with another holiday declared on " + holiday.date() + " for the same work center");
    }
}
