package software.ulpgc.presence.attendance.view;

import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

public interface AttendanceDisplay extends FeedbackDisplay, EmployeesDisplay, SuccessDisplay {
    void showPresence(CurrentPresence presence);
}
