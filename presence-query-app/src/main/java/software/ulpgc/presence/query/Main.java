package software.ulpgc.presence.query;

import software.ulpgc.presence.client.BackendAddress;
import software.ulpgc.presence.client.http.HttpPresenceGateway;
import software.ulpgc.presence.desktop.swing.DesktopLookAndFeel;
import software.ulpgc.presence.query.swing.QueryFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        DesktopLookAndFeel.apply();
        QueryFrame frame = QueryApplication.assembledOver(new HttpPresenceGateway(BackendAddress.fromEnvironment()));
        frame.setVisible(true);
        frame.refresh();
    }
}
