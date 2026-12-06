package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.desktop.view.Tone;

import javax.swing.JLabel;

public class BackendAvailabilityLabel extends JLabel {
    public BackendAvailabilityLabel() {
        super(" ");
    }

    public void showAvailability(boolean available) {
        setText(available ? "● Conectado al backend" : "● Sin conexión con el backend");
        setForeground(ToneColors.of(available ? Tone.POSITIVE : Tone.PROBLEM));
    }
}
