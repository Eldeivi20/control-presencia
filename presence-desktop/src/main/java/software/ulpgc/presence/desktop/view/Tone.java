package software.ulpgc.presence.desktop.view;

import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;

public enum Tone {
    NEUTRAL,
    POSITIVE,
    ATTENTION,
    PROBLEM;

    public static Tone of(DailyStatus status) {
        return switch (status) {
            case REST_DAY, HOLIDAY, NOT_STARTED, JUSTIFIED -> NEUTRAL;
            case PRESENT, COMPLIANT -> POSITIVE;
            case PENDING_CLOCK_OUT, WITH_INCIDENTS -> ATTENTION;
            case ABSENT -> PROBLEM;
        };
    }

    public static Tone of(IncidentType type) {
        return type == IncidentType.ABSENCE ? PROBLEM : ATTENTION;
    }

    public static Tone of(Incident incident) {
        return incident.isJustified() ? NEUTRAL : of(incident.type());
    }
}
