package software.ulpgc.presence.admin;

import software.ulpgc.presence.admin.swing.AdministrationFrame;
import software.ulpgc.presence.client.BackendAddress;
import software.ulpgc.presence.client.http.HttpPresenceGateway;
import software.ulpgc.presence.desktop.swing.DesktopLookAndFeel;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        DesktopLookAndFeel.apply();
        AdministrationFrame frame = AdministrationApplication.assembledOver(new HttpPresenceGateway(BackendAddress.fromEnvironment()));
        frame.setVisible(true);
        frame.refresh();
    }
}
