package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.desktop.view.Tone;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

public final class ToneColors {
    private static final Map<Tone, Color> COLORS = new EnumMap<>(Map.of(
            Tone.NEUTRAL, Color.DARK_GRAY,
            Tone.POSITIVE, new Color(0, 128, 0),
            Tone.ATTENTION, new Color(204, 102, 0),
            Tone.PROBLEM, new Color(178, 34, 34)));

    private ToneColors() {
    }

    public static Color of(Tone tone) {
        return COLORS.get(tone);
    }
}
