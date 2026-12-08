package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.util.List;
import java.util.Optional;

public class EmployeeSelector extends ItemSelector<Employee> implements EmployeeSelection {
    public EmployeeSelector() {
        super(Employee::id, EmployeeSelector::labelOf);
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return selectedItemId();
    }

    public void showEmployees(List<Employee> employees) {
        showItems(employees);
    }

    private static String labelOf(Employee employee) {
        return SpanishTexts.employeeOf(employee) + " (" + employee.workCenter() + ")";
    }
}
