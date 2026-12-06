package software.ulpgc.presence.attendance;

import software.ulpgc.presence.attendance.control.AttendanceAction;
import software.ulpgc.presence.attendance.swing.AttendanceFrame;
import software.ulpgc.presence.attendance.swing.DesktopLookAndFeel;
import software.ulpgc.presence.client.BackendAddress;
import software.ulpgc.presence.client.http.HttpPresenceGateway;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        DesktopLookAndFeel.apply();
        AttendanceFrame frame = AttendanceApplication.assembledOver(new HttpPresenceGateway(BackendAddress.fromEnvironment()));
        frame.setVisible(true);
        frame.run(AttendanceAction.REFRESH);
    }
}
