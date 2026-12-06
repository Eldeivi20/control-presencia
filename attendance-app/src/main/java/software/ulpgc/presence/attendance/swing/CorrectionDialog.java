package software.ulpgc.presence.attendance.swing;

import software.ulpgc.presence.attendance.view.Correction;
import software.ulpgc.presence.attendance.view.CorrectionForm;
import software.ulpgc.presence.client.model.ClockEventType;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class CorrectionDialog implements CorrectionForm {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Component parent;

    public CorrectionDialog(Component parent) {
        this.parent = parent;
    }

    @Override
    public Optional<Correction> askForCorrection() {
        JComboBox<ClockEventType> type = new JComboBox<>(ClockEventType.values());
        type.setRenderer(new ClockEventTypeRenderer());
        JTextField occurredAt = new JTextField(DATE_TIME.format(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)), 16);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Tipo de fichaje:"));
        form.add(type);
        form.add(new JLabel("Fecha y hora real (dd/MM/aaaa HH:mm):"));
        form.add(occurredAt);
        int answer = JOptionPane.showConfirmDialog(parent, form, "Registrar corrección", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return Optional.empty();
        return dateTimeIn(occurredAt.getText()).map(dateTime -> new Correction((ClockEventType) type.getSelectedItem(), dateTime));
    }

    private Optional<LocalDateTime> dateTimeIn(String text) {
        try {
            return Optional.of(LocalDateTime.parse(text.strip(), DATE_TIME));
        } catch (DateTimeParseException exception) {
            JOptionPane.showMessageDialog(parent,
                    "La fecha y hora deben tener el formato dd/MM/aaaa HH:mm, por ejemplo 25/11/2026 07:58.",
                    "Corrección no válida", JOptionPane.WARNING_MESSAGE);
            return Optional.empty();
        }
    }
}
