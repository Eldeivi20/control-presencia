package software.ulpgc.presence.desktop.control;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class RecordingScreen implements FeedbackDisplay, EmployeesDisplay {
    final List<String> problems = new ArrayList<>();
    Optional<Boolean> backendAvailable = Optional.empty();
    List<Employee> employees = List.of();

    @Override
    public void showBackendAvailability(boolean available) {
        backendAvailable = Optional.of(available);
    }

    @Override
    public void showProblem(String message) {
        problems.add(message);
    }

    @Override
    public void showEmployees(List<Employee> employees) {
        this.employees = employees;
    }
}
