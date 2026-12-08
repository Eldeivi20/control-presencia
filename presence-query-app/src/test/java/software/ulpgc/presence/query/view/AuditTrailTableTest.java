package software.ulpgc.presence.query.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.view.Workdays.WEDNESDAY;

class AuditTrailTableTest {
    @Test
    void auditEntriesShowWhenWhatAndAboutWhom() {
        AuditEntry clockIn = new AuditEntry(WEDNESDAY.atTime(8, 18, 5), "CLOCK_EVENT_REGISTERED", "EMP-001", "CLOCK_IN at 2026-11-25T08:18 from ATTENDANCE_APP");
        assertEquals(new ResultRow(List.of("25/11/2026 08:18:05", "Fichaje registrado", "EMP-001", "CLOCK_IN at 2026-11-25T08:18 from ATTENDANCE_APP"), Tone.NEUTRAL),
                AuditTrailTable.of(List.of(clockIn)).rows().getFirst());
    }
}
