package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

public final class EmployeesTable {
    public static final List<String> COLUMNS = List.of("Código", "Nombre visible", "Centro de trabajo");

    private EmployeesTable() {
    }

    public static ResultTable of(List<Employee> employees) {
        return new ResultTable(COLUMNS, employees.stream().map(EmployeesTable::rowOf).toList());
    }

    private static ResultRow rowOf(Employee employee) {
        return new ResultRow(List.of(employee.id(), employee.displayName(), employee.workCenter()), Tone.NEUTRAL);
    }
}
