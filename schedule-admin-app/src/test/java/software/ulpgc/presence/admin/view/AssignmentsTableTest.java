package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.admin.view.SampleSchedules.OFFICE;
import static software.ulpgc.presence.admin.view.SampleSchedules.RESTAURANT;

class AssignmentsTableTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 25);
    private static final Assignment LAST_SUMMER = new Assignment("EMP-001", "restaurant-split", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30));
    private static final Assignment THIS_WINTER = new Assignment("EMP-001", "office-continuous", LocalDate.of(2026, 11, 1), LocalDate.of(2027, 5, 31));
    private static final Assignment NEXT_SUMMER = new Assignment("EMP-001", "restaurant-split", LocalDate.of(2027, 6, 1), LocalDate.of(2027, 9, 30));

    @Test
    void assignmentShowsItsScheduleAndPeriodAndStandsOutWhileInForce() {
        assertEquals(new ResultRow(List.of("office-continuous · Oficina", "01/11/2026", "31/05/2027", "En vigor"), Tone.POSITIVE),
                AssignmentsTable.of(List.of(THIS_WINTER), List.of(OFFICE), TODAY).rows().getFirst());
    }

    @Test
    void assignmentsAreOrderedByTheirStartAndSayWhetherTheyHaveStartedOrFinished() {
        ResultTable assignments = AssignmentsTable.of(List.of(NEXT_SUMMER, LAST_SUMMER, THIS_WINTER), List.of(OFFICE, RESTAURANT), TODAY);
        assertEquals(List.of("Terminada", "En vigor", "Pendiente de empezar"), assignments.rows().stream().map(row -> row.cells().get(3)).toList());
        assertEquals(List.of(Tone.NEUTRAL, Tone.POSITIVE, Tone.NEUTRAL), assignments.rows().stream().map(ResultRow::tone).toList());
    }

    @Test
    void assignmentIsInForceOnItsFirstAndLastDay() {
        assertEquals("En vigor", situationOn(THIS_WINTER.from()));
        assertEquals("En vigor", situationOn(THIS_WINTER.to()));
        assertEquals("Terminada", situationOn(THIS_WINTER.to().plusDays(1)));
    }

    @Test
    void assignmentOfAnUnknownScheduleShowsItsCode() {
        assertEquals("office-continuous", AssignmentsTable.of(List.of(THIS_WINTER), List.of(), TODAY).rows().getFirst().cells().getFirst());
    }

    private static String situationOn(LocalDate day) {
        return AssignmentsTable.of(List.of(THIS_WINTER), List.of(OFFICE), day).rows().getFirst().cells().get(3);
    }
}
