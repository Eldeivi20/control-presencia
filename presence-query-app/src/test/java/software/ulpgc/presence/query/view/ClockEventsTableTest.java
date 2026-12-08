package software.ulpgc.presence.query.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.view.Workdays.WEDNESDAY;

class ClockEventsTableTest {
    @Test
    void everyClockEventShowsWhenItHappenedAndWhereItCameFrom() {
        ClockEvent clockIn = new ClockEvent("event-1", "EMP-001", WEDNESDAY.atTime(8, 18, 40), ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP);
        assertEquals(new ResultRow(List.of("miércoles 25/11/2026", "08:18", "Entrada", "Aplicación de asistencia"), Tone.NEUTRAL),
                ClockEventsTable.of(List.of(clockIn)).rows().getFirst());
    }

    @Test
    void correctionsStandOut() {
        ClockEvent correction = new ClockEvent("event-2", "EMP-001", WEDNESDAY.atTime(15, 0), ClockEventType.CLOCK_OUT, ClockEventOrigin.MANUAL_CORRECTION);
        assertEquals(Tone.ATTENTION, ClockEventsTable.of(List.of(correction)).rows().getFirst().tone());
    }
}
