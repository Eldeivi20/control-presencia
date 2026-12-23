package software.ulpgc.presence.query.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.view.Workdays.LATE_ARRIVAL;
import static software.ulpgc.presence.query.view.Workdays.OFFICE_WORKER;
import static software.ulpgc.presence.query.view.Workdays.WEDNESDAY;

class IncidentsTableTest {
    @Test
    void incidentsNameTheEmployeeTheyBelongTo() {
        assertEquals(new ResultRow(List.of("miércoles 25/11/2026", "EMP-001 · Oficinista de prueba", "Retraso", "18 min", "—"), Tone.ATTENTION),
                IncidentsTable.of(List.of(LATE_ARRIVAL), List.of(OFFICE_WORKER)).rows().getFirst());
    }

    @Test
    void incidentOfAnUnknownEmployeeKeepsTheirCode() {
        Incident absence = new Incident("EMP-009", WEDNESDAY, IncidentType.ABSENCE, 420);
        ResultRow row = IncidentsTable.of(List.of(absence), List.of(OFFICE_WORKER)).rows().getFirst();
        assertEquals(List.of("miércoles 25/11/2026", "EMP-009", "Ausencia", "7 h 00 min", "—"), row.cells());
        assertEquals(Tone.PROBLEM, row.tone());
    }

    @Test
    void justifiedIncidentShowsItsReasonWithoutStandingOut() {
        ResultRow row = IncidentsTable.of(List.of(LATE_ARRIVAL.justifiedBecause("Retraso del transporte público")), List.of(OFFICE_WORKER))
                .rows().getFirst();
        assertEquals("Retraso del transporte público", row.cells().get(4));
        assertEquals(Tone.NEUTRAL, row.tone());
    }

    @Test
    void incidentWithoutDeviationShowsNoValue() {
        Incident missingClockOut = new Incident("EMP-001", WEDNESDAY, IncidentType.MISSING_CLOCK_OUT, 0);
        assertEquals(ResultTable.NO_VALUE, IncidentsTable.of(List.of(missingClockOut), List.of(OFFICE_WORKER)).rows().getFirst().cells().get(3));
    }
}
