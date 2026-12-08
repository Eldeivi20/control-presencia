package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.AssignmentForm;
import software.ulpgc.presence.admin.view.AssignmentsTable;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.desktop.swing.DateField;
import software.ulpgc.presence.desktop.swing.EmployeeSelector;
import software.ulpgc.presence.desktop.swing.ItemSelector;
import software.ulpgc.presence.desktop.view.DateRange;

import javax.swing.JLabel;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

class AssignmentsTab extends AdministrationTab implements AssignmentForm {
    private static final Period USUAL_ASSIGNMENT_LENGTH = Period.ofYears(1);

    private final EmployeeSelector employee = new EmployeeSelector();
    private final ItemSelector<Schedule> schedule = new ItemSelector<>(Schedule::id, AdministrationTexts::scheduleOf);
    private final DateField from = new DateField(LocalDate.now());
    private final DateField to = new DateField(LocalDate.now().plus(USUAL_ASSIGNMENT_LENGTH).minusDays(1));

    AssignmentsTab() {
        super("Asignar horario", "Horarios asignados a la persona", AssignmentsTable.COLUMNS);
        addForm("Nueva asignación", new FormGrid()
                .withRow("Persona:", employee)
                .withRow("Horario:", schedule)
                .withRow("Desde:", from, new JLabel("hasta:"), to));
    }

    void onEmployeeChange(Runnable showAssignments) {
        employee.addActionListener(event -> showAssignments.run());
    }

    void showEmployees(List<Employee> employees) {
        employee.showEmployees(employees);
    }

    void showSchedules(List<Schedule> schedules) {
        schedule.showItems(schedules);
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return employee.selectedEmployeeId();
    }

    @Override
    public Optional<String> selectedScheduleId() {
        return schedule.selectedItemId();
    }

    @Override
    public DateRange selectedPeriod() {
        return new DateRange(from.selectedDay(), to.selectedDay());
    }
}
