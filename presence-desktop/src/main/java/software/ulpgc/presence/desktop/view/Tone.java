package software.ulpgc.presence.desktop.view;

import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.IncidentType;

public enum Tone {
    NEUTRAL,
    POSITIVE,
    ATTENTION,
    PROBLEM;

    public static Tone of(DailyStatus status) {
        return switch (status) {
            case REST_DAY, NOT_STARTED -> NEUTRAL;
            case PRESENT, COMPLIANT -> POSITIVE;
            case PENDING_CLOCK_OUT, WITH_INCIDENTS -> ATTENTION;
            case ABSENT -> PROBLEM;
        };
    }

    public static Tone of(IncidentType type) {
        return type == IncidentType.ABSENCE ? PROBLEM : ATTENTION;
    }
}
