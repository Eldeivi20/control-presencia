package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.EmployeeSelection;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import java.util.List;
import java.util.Optional;

public class EmployeeSelector extends JComboBox<Employee> implements EmployeeSelection {
    private final DefaultComboBoxModel<Employee> employees;

    public EmployeeSelector() {
        this(new DefaultComboBoxModel<>());
    }

    private EmployeeSelector(DefaultComboBoxModel<Employee> employees) {
        super(employees);
        this.employees = employees;
        setRenderer(new EmployeeRenderer());
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return Optional.ofNullable(getSelectedItem()).map(Employee.class::cast).map(Employee::id);
    }

    public void showEmployees(List<Employee> newEmployees) {
        Optional<String> previouslySelected = selectedEmployeeId();
        employees.removeAllElements();
        employees.addAll(newEmployees);
        newEmployees.stream()
                .filter(employee -> previouslySelected.filter(employee.id()::equals).isPresent())
                .findFirst()
                .or(() -> newEmployees.stream().findFirst())
                .ifPresent(employees::setSelectedItem);
    }
}
