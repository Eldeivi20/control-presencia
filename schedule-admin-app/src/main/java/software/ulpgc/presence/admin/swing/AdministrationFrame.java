package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.control.AdministrationAction;
import software.ulpgc.presence.admin.view.AssignmentForm;
import software.ulpgc.presence.admin.view.AssignmentsDisplay;
import software.ulpgc.presence.admin.view.AssignmentsTable;
import software.ulpgc.presence.admin.view.EmployeeForm;
import software.ulpgc.presence.admin.view.EmployeesTable;
import software.ulpgc.presence.admin.view.HolidayForm;
import software.ulpgc.presence.admin.view.HolidaysDisplay;
import software.ulpgc.presence.admin.view.HolidaysTable;
import software.ulpgc.presence.admin.view.JustificationForm;
import software.ulpgc.presence.admin.view.JustificationsDisplay;
import software.ulpgc.presence.admin.view.JustificationsTable;
import software.ulpgc.presence.admin.view.ScheduleForm;
import software.ulpgc.presence.admin.view.SchedulesDisplay;
import software.ulpgc.presence.admin.view.SchedulesTable;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.swing.BackendAvailabilityLabel;
import software.ulpgc.presence.desktop.swing.MessageLabel;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AdministrationFrame extends JFrame
        implements FeedbackDisplay, SuccessDisplay, EmployeesDisplay, SchedulesDisplay, AssignmentsDisplay, HolidaysDisplay, JustificationsDisplay {
    private static final Dimension INITIAL_SIZE = new Dimension(1240, 760);
    private static final Dimension MINIMUM_SIZE = new Dimension(1000, 640);

    private final Map<AdministrationAction, Command> commands = new EnumMap<>(AdministrationAction.class);
    private final SchedulesTab schedulesTab = new SchedulesTab();
    private final AssignmentsTab assignmentsTab = new AssignmentsTab();
    private final EmployeesTab employeesTab = new EmployeesTab();
    private final HolidaysTab holidaysTab = new HolidaysTab();
    private final JustificationsTab justificationsTab = new JustificationsTab();
    private final BackendAvailabilityLabel backendAvailability = new BackendAvailabilityLabel();
    private final MessageLabel message = new MessageLabel();

    public AdministrationFrame() {
        super("Control de presencia - Definición de horarios");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        schedulesTab.onAction(() -> run(AdministrationAction.DEFINE_SCHEDULE));
        assignmentsTab.onAction(() -> run(AdministrationAction.ASSIGN_SCHEDULE));
        assignmentsTab.onEmployeeChange(() -> run(AdministrationAction.SHOW_ASSIGNMENTS));
        employeesTab.onAction(() -> run(AdministrationAction.REGISTER_EMPLOYEE));
        holidaysTab.onAction(() -> run(AdministrationAction.DECLARE_HOLIDAY));
        justificationsTab.onAction(() -> run(AdministrationAction.JUSTIFY_INCIDENTS));
        justificationsTab.onEmployeeChange(() -> run(AdministrationAction.SHOW_JUSTIFICATIONS));
        setContentPane(content());
        setSize(INITIAL_SIZE);
        setMinimumSize(MINIMUM_SIZE);
        setLocationRelativeTo(null);
    }

    public void put(AdministrationAction action, Command command) {
        commands.put(action, command);
    }

    public void run(AdministrationAction action) {
        Optional.ofNullable(commands.get(action)).ifPresent(Command::execute);
    }

    public void refresh() {
        run(AdministrationAction.LOAD_SCHEDULES);
        run(AdministrationAction.LOAD_EMPLOYEES);
        run(AdministrationAction.LOAD_HOLIDAYS);
    }

    public ScheduleForm scheduleForm() {
        return schedulesTab;
    }

    public AssignmentForm assignmentForm() {
        return assignmentsTab;
    }

    public EmployeeForm employeeForm() {
        return employeesTab;
    }

    public HolidayForm holidayForm() {
        return holidaysTab;
    }

    public JustificationForm justificationForm() {
        return justificationsTab;
    }

    @Override
    public void showBackendAvailability(boolean available) {
        backendAvailability.showAvailability(available);
    }

    @Override
    public void showProblem(String text) {
        message.showProblem(text);
    }

    @Override
    public void showSuccess(String text) {
        message.showSuccess(text);
    }

    @Override
    public void showSchedules(List<Schedule> schedules) {
        markBackendAvailable();
        schedulesTab.display(SchedulesTable.of(schedules));
        assignmentsTab.showSchedules(schedules);
    }

    @Override
    public void showEmployees(List<Employee> employees) {
        markBackendAvailable();
        employeesTab.display(EmployeesTable.of(employees));
        assignmentsTab.showEmployees(employees);
        holidaysTab.showEmployees(employees);
        justificationsTab.showEmployees(employees);
    }

    @Override
    public void showAssignments(List<Assignment> assignments, List<Schedule> schedules) {
        markBackendAvailable();
        assignmentsTab.display(AssignmentsTable.of(assignments, schedules, LocalDate.now()));
    }

    @Override
    public void showHolidays(List<Holiday> holidays) {
        markBackendAvailable();
        holidaysTab.display(HolidaysTable.of(holidays));
    }

    @Override
    public void showJustifications(List<Justification> justifications) {
        markBackendAvailable();
        justificationsTab.display(JustificationsTable.of(justifications));
    }

    private void markBackendAvailable() {
        showBackendAvailability(true);
        message.clear();
    }

    private JPanel content() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Horarios", schedulesTab);
        tabs.addTab("Asignaciones", assignmentsTab);
        tabs.addTab("Personas", employeesTab);
        tabs.addTab("Festivos", holidaysTab);
        tabs.addTab("Justificaciones", justificationsTab);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(header(), BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        content.add(message, BorderLayout.SOUTH);
        return content;
    }

    private JPanel header() {
        JLabel title = new JLabel("Definición de horarios");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JButton refreshButton = new JButton("Actualizar");
        refreshButton.addActionListener(event -> refresh());
        JPanel backendControls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 12, 0));
        backendControls.add(backendAvailability);
        backendControls.add(refreshButton);
        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(backendControls, BorderLayout.EAST);
        return header;
    }
}
