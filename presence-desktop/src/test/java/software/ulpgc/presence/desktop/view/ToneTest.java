package software.ulpgc.presence.desktop.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.IncidentType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ToneTest {
    @Test
    void workdaysAreTonedByHowWellTheyGo() {
        assertEquals(Tone.NEUTRAL, Tone.of(DailyStatus.REST_DAY));
        assertEquals(Tone.POSITIVE, Tone.of(DailyStatus.COMPLIANT));
        assertEquals(Tone.ATTENTION, Tone.of(DailyStatus.WITH_INCIDENTS));
        assertEquals(Tone.PROBLEM, Tone.of(DailyStatus.ABSENT));
    }

    @Test
    void absencesAreProblemsAndTheOtherIncidentsNeedAttention() {
        assertEquals(Tone.PROBLEM, Tone.of(IncidentType.ABSENCE));
        assertEquals(Tone.ATTENTION, Tone.of(IncidentType.LATE_ARRIVAL));
        assertEquals(Tone.ATTENTION, Tone.of(IncidentType.MISSING_CLOCK_OUT));
    }
}
