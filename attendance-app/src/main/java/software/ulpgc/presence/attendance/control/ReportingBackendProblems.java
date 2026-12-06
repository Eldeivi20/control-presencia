package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.attendance.view.SpanishTexts;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.BackendUnavailableException;

public class ReportingBackendProblems implements Command {
    private final Command command;
    private final AttendanceDisplay display;

    public ReportingBackendProblems(Command command, AttendanceDisplay display) {
        this.command = command;
        this.display = display;
    }

    @Override
    public void execute() {
        try {
            command.execute();
        } catch (BackendUnavailableException exception) {
            display.showBackendAvailability(false);
            display.showProblem(SpanishTexts.UNAVAILABLE_BACKEND);
        } catch (BackendRejectedRequestException rejection) {
            display.showProblem(SpanishTexts.problemOf(rejection));
        }
    }
}
