package software.ulpgc.presence.domain.exceptions;

public class NoWorkingDaysException extends InvalidScheduleException {
    public NoWorkingDaysException() {
        super("A weekly timetable needs at least one working day");
    }
}
