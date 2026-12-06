package software.ulpgc.presence.attendance.view;

import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.Employee;

import java.util.List;

public interface AttendanceDisplay {
    void showBackendAvailability(boolean available);

    void showEmployees(List<Employee> employees);

    void showPresence(CurrentPresence presence);

    void showSuccess(String message);

    void showProblem(String message);
}
