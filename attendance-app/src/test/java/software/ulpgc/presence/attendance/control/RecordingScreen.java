package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.attendance.view.EmployeeSelection;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.Employee;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class RecordingScreen implements AttendanceDisplay, EmployeeSelection {
    final List<String> successes = new ArrayList<>();
    final List<String> problems = new ArrayList<>();
    Optional<String> selectedEmployee = Optional.of("EMP-001");
    Optional<Boolean> backendAvailable = Optional.empty();
    List<Employee> employees = List.of();
    Optional<CurrentPresence> presence = Optional.empty();

    @Override
    public Optional<String> selectedEmployeeId() {
        return selectedEmployee;
    }

    @Override
    public void showBackendAvailability(boolean available) {
        backendAvailable = Optional.of(available);
    }

    @Override
    public void showEmployees(List<Employee> employees) {
        this.employees = employees;
    }

    @Override
    public void showPresence(CurrentPresence presence) {
        this.presence = Optional.of(presence);
    }

    @Override
    public void showSuccess(String message) {
        successes.add(message);
    }

    @Override
    public void showProblem(String message) {
        problems.add(message);
    }
}
