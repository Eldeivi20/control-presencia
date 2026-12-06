package software.ulpgc.presence.attendance.swing;

import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Collections;

public final class DesktopLookAndFeel {
    private static final String PREFERRED_FONT_FAMILY = "Segoe UI";
    private static final int READABLE_FONT_SIZE = 13;

    private DesktopLookAndFeel() {
    }

    public static void apply() {
        useSystemLookAndFeel();
        useReadableFonts();
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException exception) {
            System.err.println("Using the default look and feel: " + exception.getMessage());
        }
    }

    private static void useReadableFonts() {
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        Collections.list(defaults.keys()).forEach(key -> {
            if (defaults.get(key) instanceof FontUIResource font) UIManager.put(key, readable(font));
        });
    }

    private static FontUIResource readable(FontUIResource font) {
        String family = isInstalled(PREFERRED_FONT_FAMILY) ? PREFERRED_FONT_FAMILY : font.getFamily();
        return new FontUIResource(family, font.getStyle(), Math.max(font.getSize(), READABLE_FONT_SIZE));
    }

    private static boolean isInstalled(String family) {
        return Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains(family);
    }
}
