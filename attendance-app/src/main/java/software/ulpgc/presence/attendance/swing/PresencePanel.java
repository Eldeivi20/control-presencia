package software.ulpgc.presence.attendance.swing;

import software.ulpgc.presence.attendance.view.PresenceSummary;
import software.ulpgc.presence.desktop.swing.ToneColors;
import software.ulpgc.presence.desktop.view.Tone;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.stream.Stream;

class PresencePanel extends JPanel {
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
        headline.setForeground(ToneColors.of(summary.clockedIn() ? Tone.POSITIVE : Tone.NEUTRAL));
        workday.setText(summary.workday());
        workday.setForeground(ToneColors.of(summary.status().map(Tone::of).orElse(Tone.NEUTRAL)));
        expectedHours.setText(blankIfEmpty(summary.expectedHours()));
        workedTime.setText(blankIfEmpty(summary.workedTime()));
        incidents.setText(summary.incidents().isEmpty() ? "Sin incidencias" : "Incidencias: " + String.join(", ", summary.incidents()));
        incidents.setForeground(ToneColors.of(summary.incidents().isEmpty() ? Tone.NEUTRAL : Tone.ATTENTION));
    }

    private static String blankIfEmpty(String text) {
        return text.isEmpty() ? " " : text;
    }
}
