package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.swing.EmployeeSelector;
import software.ulpgc.presence.desktop.swing.PeriodFields;
import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.query.view.ClockEventsTable;

import javax.swing.JLabel;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class ClockEventsTab extends QueryTab implements EmployeeSelection, PeriodSelection {
    private final EmployeeSelector employee = new EmployeeSelector();
    private final PeriodFields period = new PeriodFields(DateRange.twoWeeksEndingOn(LocalDate.now()));
    private final ResultTableView clockEvents = new ResultTableView(ClockEventsTable.COLUMNS);

    ClockEventsTab() {
        addFilters(new JLabel("Persona:"), employee, period);
        addResults(clockEvents);
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return employee.selectedEmployeeId();
    }

    @Override
    public DateRange selectedPeriod() {
        return period.selectedPeriod();
    }

    void showEmployees(List<Employee> employees) {
        employee.showEmployees(employees);
    }

    void display(ResultTable registeredClockEvents) {
        clockEvents.display(registeredClockEvents);
    }
}
