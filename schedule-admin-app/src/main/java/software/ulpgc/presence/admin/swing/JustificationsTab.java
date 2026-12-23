package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.view.JustificationForm;
import software.ulpgc.presence.admin.view.JustificationsTable;
import software.ulpgc.presence.admin.view.ScopeOption;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.swing.DateField;
import software.ulpgc.presence.desktop.swing.EmployeeSelector;
import software.ulpgc.presence.desktop.swing.ItemSelector;
import software.ulpgc.presence.desktop.view.DateRange;

import javax.swing.JLabel;
import javax.swing.JTextField;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.admin.swing.FormGrid.hint;

class JustificationsTab extends AdministrationTab implements JustificationForm {
    private final EmployeeSelector employee = new EmployeeSelector();
    private final DateField from = new DateField(LocalDate.now());
    private final DateField to = new DateField(LocalDate.now());
    private final ItemSelector<ScopeOption<IncidentType>> incidentType = new ItemSelector<>(ScopeOption::label, ScopeOption::label);
    private final JTextField reason = new JTextField(36);

    JustificationsTab() {
        super("Justificar", "Justificaciones de la persona", JustificationsTable.COLUMNS);
        addForm("Nueva justificación", new FormGrid()
                .withRow("Persona:", employee)
                .withRow("Desde:", from, new JLabel("hasta:"), to)
                .withRow("Incidencias:", incidentType, hint("Se justifican las de ese tipo, o todas, de cada día del periodo"))
                .withRow("Motivo:", reason, hint("Por ejemplo, Cita médica")));
        incidentType.showItems(ScopeOption.incidentTypes());
    }

    void onEmployeeChange(Runnable showJustifications) {
        employee.addActionListener(event -> showJustifications.run());
    }

    void showEmployees(List<Employee> employees) {
        employee.showEmployees(employees);
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return employee.selectedEmployeeId();
    }

    @Override
    public DateRange selectedPeriod() {
        return new DateRange(from.selectedDay(), to.selectedDay());
    }

    @Override
    public Optional<IncidentType> selectedIncidentType() {
        return incidentType.selectedItem().flatMap(ScopeOption::value);
    }

    @Override
    public String reason() {
        return reason.getText().strip();
    }
}
