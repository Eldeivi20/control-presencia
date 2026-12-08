package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.swing.EmployeeSelector;
import software.ulpgc.presence.desktop.swing.PeriodFields;
import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.query.view.AttendanceReportSummary;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class AttendanceReportTab extends QueryTab implements EmployeeSelection, PeriodSelection {
    private final EmployeeSelector employee = new EmployeeSelector();
    private final PeriodFields period = new PeriodFields(DateRange.twoWeeksEndingOn(LocalDate.now()));
    private final JLabel heading = new JLabel("Elige una persona y un periodo y pulsa Consultar.");
    private final ResultTableView days = new ResultTableView(AttendanceReportSummary.COLUMNS);
    private final JLabel totals = new JLabel(" ");

    AttendanceReportTab() {
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 15f));
        totals.setFont(totals.getFont().deriveFont(Font.BOLD));
        addFilters(new JLabel("Persona:"), employee, period);
        addResults(summary());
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

    void display(AttendanceReportSummary summary) {
        heading.setText(summary.heading());
        days.display(summary.days());
        totals.setText(summary.totals());
    }

    private JPanel summary() {
        JPanel summary = new JPanel(new BorderLayout(0, 8));
        summary.add(heading, BorderLayout.NORTH);
        summary.add(days, BorderLayout.CENTER);
        summary.add(totals, BorderLayout.SOUTH);
        return summary;
    }
}
