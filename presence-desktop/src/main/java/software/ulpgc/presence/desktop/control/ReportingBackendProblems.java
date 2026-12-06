package software.ulpgc.presence.desktop.control;

import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.BackendUnavailableException;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SpanishTexts;

public class ReportingBackendProblems implements Command {
    private final Command command;
    private final FeedbackDisplay display;

    public ReportingBackendProblems(Command command, FeedbackDisplay display) {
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
