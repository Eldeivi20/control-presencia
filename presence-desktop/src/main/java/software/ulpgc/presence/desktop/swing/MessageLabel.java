package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.desktop.view.Tone;

import javax.swing.JLabel;

public class MessageLabel extends JLabel {
    private static final String NO_MESSAGE = " ";

    public MessageLabel() {
        super(NO_MESSAGE);
    }

    public void showSuccess(String message) {
        display(message, Tone.POSITIVE);
    }

    public void showProblem(String message) {
        display(message, Tone.PROBLEM);
    }

    public void clear() {
        setText(NO_MESSAGE);
    }

    private void display(String message, Tone tone) {
        setForeground(ToneColors.of(tone));
        setText(message);
    }
}
