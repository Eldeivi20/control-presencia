package software.ulpgc.presence.desktop.view;

public interface FeedbackDisplay {
    void showBackendAvailability(boolean available);

    void showProblem(String message);
}
