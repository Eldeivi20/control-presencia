package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JustificationsTableTest {
    private static final LocalDate TUESDAY_17 = LocalDate.of(2026, 11, 17);
    private static final Justification MEDICAL_APPOINTMENT = Justification.ofIncidentType("EMP-001", TUESDAY_17, TUESDAY_17,
            IncidentType.ABSENCE, "Cita médica");
    private static final Justification SICK_LEAVE = Justification.ofEveryIncident("EMP-001", TUESDAY_17.minusDays(10), TUESDAY_17.minusDays(8),
            "Baja médica");

    @Test
    void justificationShowsItsPeriodTheIncidentsItCoversAndItsReason() {
        assertEquals(new ResultRow(List.of("17/11/2026", "17/11/2026", "Ausencia", "Cita médica"), Tone.NEUTRAL),
                JustificationsTable.of(List.of(MEDICAL_APPOINTMENT)).rows().getFirst());
    }

    @Test
    void justificationsAreOrderedByTheirStartAndMaySpanEveryIncident() {
        ResultTable justifications = JustificationsTable.of(List.of(MEDICAL_APPOINTMENT, SICK_LEAVE));
        assertEquals(List.of("Desde", "Hasta", "Incidencias", "Motivo"), justifications.columns());
        assertEquals(List.of("07/11/2026", "09/11/2026", "Todas las incidencias", "Baja médica"), justifications.rows().getFirst().cells());
    }
}
