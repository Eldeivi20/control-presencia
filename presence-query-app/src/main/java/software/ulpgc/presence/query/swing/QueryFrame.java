package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.swing.BackendAvailabilityLabel;
import software.ulpgc.presence.desktop.swing.MessageLabel;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.query.control.QueryAction;
import software.ulpgc.presence.query.view.AttendanceReportDisplay;
import software.ulpgc.presence.query.view.AttendanceReportSummary;
import software.ulpgc.presence.query.view.AuditTrailDisplay;
import software.ulpgc.presence.query.view.AuditTrailTable;
import software.ulpgc.presence.query.view.ClockEventsDisplay;
import software.ulpgc.presence.query.view.ClockEventsTable;
import software.ulpgc.presence.query.view.DailyOverviewDisplay;
import software.ulpgc.presence.query.view.DailyOverviewTable;
import software.ulpgc.presence.query.view.DaySelection;
import software.ulpgc.presence.query.view.IncidentTypeSelection;
import software.ulpgc.presence.query.view.IncidentsDisplay;
import software.ulpgc.presence.query.view.IncidentsTable;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class QueryFrame extends JFrame implements FeedbackDisplay, EmployeesDisplay, DailyOverviewDisplay, AttendanceReportDisplay,
        ClockEventsDisplay, IncidentsDisplay, AuditTrailDisplay {
    private static final Dimension INITIAL_SIZE = new Dimension(1240, 700);
    private static final Dimension MINIMUM_SIZE = new Dimension(900, 520);

    private final Map<QueryAction, Command> commands = new EnumMap<>(QueryAction.class);
    private final Map<Component, QueryAction> queryOfTab = new HashMap<>();
    private final DailyOverviewTab dailyOverviewTab = new DailyOverviewTab();
    private final AttendanceReportTab attendanceReportTab = new AttendanceReportTab();
    private final ClockEventsTab clockEventsTab = new ClockEventsTab();
    private final IncidentsTab incidentsTab = new IncidentsTab();
    private final AuditTrailTab auditTrailTab = new AuditTrailTab();
    private final JTabbedPane tabs = new JTabbedPane();
    private final BackendAvailabilityLabel backendAvailability = new BackendAvailabilityLabel();
    private final MessageLabel message = new MessageLabel();

    public QueryFrame() {
        super("Control de presencia - Consulta de presencia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addTab("Estado del día", dailyOverviewTab, QueryAction.SHOW_DAILY_OVERVIEW);
        addTab("Resumen por persona", attendanceReportTab, QueryAction.SHOW_ATTENDANCE_REPORT);
        addTab("Fichajes", clockEventsTab, QueryAction.SHOW_CLOCK_EVENTS);
        addTab("Incidencias", incidentsTab, QueryAction.SHOW_INCIDENTS);
        addTab("Auditoría", auditTrailTab, QueryAction.SHOW_AUDIT_TRAIL);
        tabs.addChangeListener(event -> runVisibleTabQuery());
        setContentPane(content());
        setSize(INITIAL_SIZE);
        setMinimumSize(MINIMUM_SIZE);
        setLocationRelativeTo(null);
    }

    public void put(QueryAction action, Command command) {
        commands.put(action, command);
    }

    public void run(QueryAction action) {
        Optional.ofNullable(commands.get(action)).ifPresent(Command::execute);
    }

    public void refresh() {
        run(QueryAction.LOAD_EMPLOYEES);
        runVisibleTabQuery();
    }

    public DaySelection overviewDaySelection() {
        return dailyOverviewTab;
    }

    public EmployeeSelection reportEmployeeSelection() {
        return attendanceReportTab;
    }

    public PeriodSelection reportPeriodSelection() {
        return attendanceReportTab;
    }

    public EmployeeSelection clockEventsEmployeeSelection() {
        return clockEventsTab;
    }

    public PeriodSelection clockEventsPeriodSelection() {
        return clockEventsTab;
    }

    public PeriodSelection incidentsPeriodSelection() {
        return incidentsTab;
    }

    public IncidentTypeSelection incidentTypeSelection() {
        return incidentsTab;
    }

    public PeriodSelection auditPeriodSelection() {
        return auditTrailTab;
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
    public void showEmployees(List<Employee> employees) {
        markBackendAvailable();
        attendanceReportTab.showEmployees(employees);
        clockEventsTab.showEmployees(employees);
    }

    @Override
    public void showDailyOverview(List<EmployeeDailyAttendance> overview) {
        markBackendAvailable();
        dailyOverviewTab.display(DailyOverviewTable.of(overview));
    }

    @Override
    public void showAttendanceReport(AttendanceReport report) {
        markBackendAvailable();
        attendanceReportTab.display(AttendanceReportSummary.of(report));
    }

    @Override
    public void showClockEvents(List<ClockEvent> clockEvents) {
        markBackendAvailable();
        clockEventsTab.display(ClockEventsTable.of(clockEvents));
    }

    @Override
    public void showIncidents(List<Incident> incidents, List<Employee> employees) {
        markBackendAvailable();
        incidentsTab.display(IncidentsTable.of(incidents, employees));
    }

    @Override
    public void showAuditEntries(List<AuditEntry> entries) {
        markBackendAvailable();
        auditTrailTab.display(AuditTrailTable.of(entries));
    }

    private void markBackendAvailable() {
        showBackendAvailability(true);
        message.clear();
    }

    private void addTab(String title, QueryTab tab, QueryAction query) {
        tab.onQuery(() -> run(query));
        tabs.addTab(title, tab);
        queryOfTab.put(tab, query);
    }

    private void runVisibleTabQuery() {
        Optional.ofNullable(queryOfTab.get(tabs.getSelectedComponent())).ifPresent(this::run);
    }

    private JPanel content() {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(header(), BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        content.add(message, BorderLayout.SOUTH);
        return content;
    }

    private JPanel header() {
        JLabel title = new JLabel("Consulta de presencia");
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
