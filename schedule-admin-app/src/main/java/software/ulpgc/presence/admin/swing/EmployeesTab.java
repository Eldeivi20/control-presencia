package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.view.EmployeeForm;
import software.ulpgc.presence.admin.view.EmployeesTable;
import software.ulpgc.presence.client.model.Employee;

import javax.swing.JTextField;

import static software.ulpgc.presence.admin.swing.FormGrid.hint;

class EmployeesTab extends AdministrationTab implements EmployeeForm {
    private final JTextField code = new JTextField(12);
    private final JTextField displayName = new JTextField(28);
    private final JTextField workCenter = new JTextField(28);

    EmployeesTab() {
        super("Dar de alta", "Personas dadas de alta", EmployeesTable.COLUMNS);
        addForm("Nueva persona", new FormGrid()
                .withRow("Código:", code, hint("Identificador único, como EMP-006"))
                .withRow("Nombre visible:", displayName, hint("Nombre con el que aparecerá en las aplicaciones"))
                .withRow("Centro de trabajo:", workCenter));
    }

    @Override
    public Employee employeeToRegister() {
        return new Employee(code.getText().strip(), displayName.getText().strip(), workCenter.getText().strip());
    }
}
