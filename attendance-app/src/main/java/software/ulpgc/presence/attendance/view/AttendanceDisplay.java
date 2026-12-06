package software.ulpgc.presence.attendance.view;

import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;

public interface AttendanceDisplay extends FeedbackDisplay, EmployeesDisplay {
    void showPresence(CurrentPresence presence);

    void showSuccess(String message);
}
