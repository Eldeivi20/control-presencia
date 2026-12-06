package software.ulpgc.presence.attendance.swing;

import software.ulpgc.presence.attendance.control.AttendanceAction;
import software.ulpgc.presence.attendance.control.Command;
import software.ulpgc.presence.attendance.view.AttendanceDisplay;
import software.ulpgc.presence.attendance.view.EmployeeSelection;
import software.ulpgc.presence.attendance.view.PresenceSummary;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.Employee;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AttendanceFrame extends JFrame implements AttendanceDisplay, EmployeeSelection {
    private static final Color SUCCESS = new Color(0, 128, 0);
    private static final Color PROBLEM = new Color(178, 34, 34);

    private final Map<AttendanceAction, Command> commands = new EnumMap<>(AttendanceAction.class);
    private final DefaultComboBoxModel<Employee> employeeModel = new DefaultComboBoxModel<>();
    private final JComboBox<Employee> employeeSelector = new JComboBox<>(employeeModel);
    private final JLabel backendStatus = new JLabel(" ");
    private final PresencePanel presencePanel = new PresencePanel();
    private final JLabel message = new JLabel(" ");

    public AttendanceFrame() {
        super("Control de presencia - Registro de asistencia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        employeeSelector.setRenderer(new EmployeeRenderer());
        employeeSelector.addActionListener(event -> run(AttendanceAction.SHOW_PRESENCE));
        setContentPane(content());
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    public void put(AttendanceAction action, Command command) {
        commands.put(action, command);
    }

    public void run(AttendanceAction action) {
        Optional.ofNullable(commands.get(action)).ifPresent(Command::execute);
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return Optional.ofNullable(employeeSelector.getSelectedItem())
                .map(Employee.class::cast)
                .map(Employee::id);
    }

    @Override
    public void showBackendAvailability(boolean available) {
        backendStatus.setText(available ? "● Conectado al backend" : "● Sin conexión con el backend");
        backendStatus.setForeground(available ? SUCCESS : PROBLEM);
    }

    @Override
    public void showEmployees(List<Employee> employees) {
        showBackendAvailability(true);
        employeeModel.removeAllElements();
        employeeModel.addAll(employees);
        if (!employees.isEmpty()) employeeSelector.setSelectedIndex(0);
    }

    @Override
    public void showPresence(CurrentPresence presence) {
        showBackendAvailability(true);
        presencePanel.display(PresenceSummary.of(presence));
    }

    @Override
    public void showSuccess(String text) {
        message.setForeground(SUCCESS);
        message.setText(text);
    }

    @Override
    public void showProblem(String text) {
        message.setForeground(PROBLEM);
        message.setText(text);
    }

    private JPanel content() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(header(), BorderLayout.NORTH);
        content.add(clockingArea(), BorderLayout.CENTER);
        content.add(footer(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel header() {
        JLabel title = new JLabel("Registro de asistencia");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(backendStatus, BorderLayout.EAST);
        JPanel employeeRow = new JPanel(new BorderLayout(8, 0));
        employeeRow.add(new JLabel("Persona:"), BorderLayout.WEST);
        employeeRow.add(employeeSelector, BorderLayout.CENTER);
        employeeRow.add(button("Actualizar", AttendanceAction.REFRESH), BorderLayout.EAST);
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 10));
        header.add(titleRow);
        header.add(employeeRow);
        return header;
    }

    private JPanel clockingArea() {
        JPanel buttons = new JPanel(new GridLayout(1, 2, 16, 0));
        buttons.add(clockingButton("Fichar entrada", AttendanceAction.CLOCK_IN));
        buttons.add(clockingButton("Fichar salida", AttendanceAction.CLOCK_OUT));
        JPanel area = new JPanel(new BorderLayout(0, 14));
        area.add(buttons, BorderLayout.NORTH);
        area.add(presencePanel, BorderLayout.CENTER);
        return area;
    }

    private JPanel footer() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.add(message, BorderLayout.CENTER);
        footer.add(button("Registrar corrección…", AttendanceAction.REGISTER_CORRECTION), BorderLayout.EAST);
        return footer;
    }

    private JButton button(String text, AttendanceAction action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> run(action));
        return button;
    }

    private JButton clockingButton(String text, AttendanceAction action) {
        JButton button = button(text, action);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
        button.setPreferredSize(new Dimension(240, 64));
        return button;
    }
}
