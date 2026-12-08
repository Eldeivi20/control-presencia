package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeesTableTest {
    @Test
    void everyEmployeeShowsItsCodeNameAndWorkCenter() {
        ResultTable employees = EmployeesTable.of(List.of(new Employee("EMP-001", "Oficinista de prueba", "Oficina central")));
        assertEquals(List.of("Código", "Nombre visible", "Centro de trabajo"), employees.columns());
        assertEquals(List.of(new ResultRow(List.of("EMP-001", "Oficinista de prueba", "Oficina central"), Tone.NEUTRAL)), employees.rows());
    }
}
