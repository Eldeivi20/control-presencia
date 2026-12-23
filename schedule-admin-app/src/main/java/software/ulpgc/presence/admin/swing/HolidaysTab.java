package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.view.HolidayForm;
import software.ulpgc.presence.admin.view.HolidaysTable;
import software.ulpgc.presence.admin.view.ScopeOption;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.desktop.swing.DateField;
import software.ulpgc.presence.desktop.swing.ItemSelector;

import javax.swing.JTextField;
import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.admin.swing.FormGrid.hint;

class HolidaysTab extends AdministrationTab implements HolidayForm {
    private final DateField date = new DateField(LocalDate.now());
    private final JTextField name = new JTextField(28);
    private final ItemSelector<ScopeOption<String>> workCenter = new ItemSelector<>(ScopeOption::label, ScopeOption::label);

    HolidaysTab() {
        super("Declarar festivo", "Festivos declarados", HolidaysTable.COLUMNS);
        addForm("Nuevo festivo", new FormGrid()
                .withRow("Fecha:", date)
                .withRow("Nombre:", name, hint("Por ejemplo, Fiesta local"))
                .withRow("Centro de trabajo:", workCenter, hint("Los turnos rotatorios y las guardias se cubren también en festivo")));
        workCenter.showItems(ScopeOption.workCentersOf(List.of()));
    }

    void showEmployees(List<Employee> employees) {
        workCenter.showItems(ScopeOption.workCentersOf(employees));
    }

    @Override
    public Holiday holidayToDeclare() {
        return new Holiday(date.selectedDay(), name.getText().strip(), workCenter.selectedItem().flatMap(ScopeOption::value).orElse(null));
    }
}
