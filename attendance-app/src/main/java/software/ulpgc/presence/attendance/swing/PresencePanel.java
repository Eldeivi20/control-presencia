package software.ulpgc.presence.attendance.swing;

import software.ulpgc.presence.attendance.view.PresenceSummary;
import software.ulpgc.presence.client.model.DailyStatus;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

class PresencePanel extends JPanel {
    private static final Color INSIDE = new Color(0, 128, 0);
    private static final Color NEUTRAL = Color.DARK_GRAY;
    private static final Color ATTENTION = new Color(204, 102, 0);
    private static final Color PROBLEM = new Color(178, 34, 34);
    private static final Map<DailyStatus, Color> STATUS_COLORS = new EnumMap<>(Map.of(
            DailyStatus.REST_DAY, NEUTRAL,
            DailyStatus.NOT_STARTED, NEUTRAL,
            DailyStatus.PRESENT, INSIDE,
            DailyStatus.PENDING_CLOCK_OUT, ATTENTION,
            DailyStatus.ABSENT, PROBLEM,
            DailyStatus.COMPLIANT, INSIDE,
            DailyStatus.WITH_INCIDENTS, ATTENTION));

    private final JLabel headline = new JLabel("Selecciona una persona");
    private final JLabel workday = new JLabel(" ");
    private final JLabel expectedHours = new JLabel(" ");
    private final JLabel workedTime = new JLabel(" ");
    private final JLabel incidents = new JLabel(" ");

    PresencePanel() {
        super(new GridLayout(0, 1, 0, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Estado actual"),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        headline.setFont(headline.getFont().deriveFont(Font.BOLD, 20f));
        workday.setFont(workday.getFont().deriveFont(Font.BOLD, 15f));
        Stream.of(headline, workday, expectedHours, workedTime, incidents).forEach(this::add);
    }

    void display(PresenceSummary summary) {
        headline.setText(summary.headline());
        headline.setForeground(summary.clockedIn() ? INSIDE : NEUTRAL);
        workday.setText(summary.workday());
        workday.setForeground(summary.status().map(STATUS_COLORS::get).orElse(NEUTRAL));
        expectedHours.setText(blankIfEmpty(summary.expectedHours()));
        workedTime.setText(blankIfEmpty(summary.workedTime()));
        incidents.setText(summary.incidents().isEmpty() ? "Sin incidencias" : "Incidencias: " + String.join(", ", summary.incidents()));
        incidents.setForeground(summary.incidents().isEmpty() ? NEUTRAL : ATTENTION);
    }

    private static String blankIfEmpty(String text) {
        return text.isEmpty() ? " " : text;
    }
}
