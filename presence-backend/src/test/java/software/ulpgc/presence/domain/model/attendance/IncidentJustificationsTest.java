package software.ulpgc.presence.domain.model.attendance;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.exceptions.OverlappingJustificationException;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentJustificationsTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    private static final EmployeeId WAITER = new EmployeeId("EMP-002");
    private static final Justification SICK_LEAVE = Justification.ofIncidentType(
            OFFICE_WORKER, new DateRange(november(23), november(25)), IncidentType.ABSENCE, "Sick leave");
    private static final Justification MEDICAL_APPOINTMENT = Justification.ofIncidentType(
            OFFICE_WORKER, DateRange.singleDay(november(26)), IncidentType.LATE_ARRIVAL, "Medical appointment");

    private final IncidentJustifications justifications = IncidentJustifications.none().add(MEDICAL_APPOINTMENT).add(SICK_LEAVE);

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    private static Incident absenceOf(EmployeeId employeeId, LocalDate date) {
        return new Incident(employeeId, date, IncidentType.ABSENCE, Duration.ofHours(7));
    }

    @Test
    void incidentCoveredByAJustificationTakesItsReason() {
        assertEquals(Optional.of("Sick leave"), justifications.applyTo(absenceOf(OFFICE_WORKER, november(24))).justification());
    }

    @Test
    void incidentOutsideThePeriodStaysUnjustified() {
        Incident absence = absenceOf(OFFICE_WORKER, november(27));
        assertEquals(absence, justifications.applyTo(absence));
    }

    @Test
    void incidentOfAnotherTypeStaysUnjustified() {
        Incident earlyDeparture = new Incident(OFFICE_WORKER, november(24), IncidentType.EARLY_DEPARTURE, Duration.ofMinutes(45));
        assertEquals(earlyDeparture, justifications.applyTo(earlyDeparture));
    }

    @Test
    void incidentOfAnotherEmployeeStaysUnjustified() {
        Incident absence = absenceOf(WAITER, november(24));
        assertEquals(absence, justifications.applyTo(absence));
    }

    @Test
    void justificationOfEveryIncidentCoversAnyType() {
        IncidentJustifications strike = IncidentJustifications.none()
                .add(Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(november(27)), "Strike"));
        Incident earlyDeparture = new Incident(OFFICE_WORKER, november(27), IncidentType.EARLY_DEPARTURE, Duration.ofMinutes(45));
        assertEquals(Optional.of("Strike"), strike.applyTo(earlyDeparture).justification());
    }

    @Test
    void justificationsAreKeptInOrderOfStart() {
        assertEquals(List.of(SICK_LEAVE, MEDICAL_APPOINTMENT), justifications.justifications());
    }

    @Test
    void sameIncidentsCannotBeJustifiedTwice() {
        assertThrows(OverlappingJustificationException.class, () -> justifications.add(Justification.ofIncidentType(
                OFFICE_WORKER, new DateRange(november(25), november(27)), IncidentType.ABSENCE, "Family matters")));
    }

    @Test
    void justificationOfEveryIncidentCannotOverlapAnotherJustification() {
        assertThrows(OverlappingJustificationException.class, () -> justifications.add(
                Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(november(26)), "Strike")));
    }

    @Test
    void otherIncidentTypesAndOtherEmployeesMayBeJustifiedOnTheSameDays() {
        assertDoesNotThrow(() -> justifications
                .add(Justification.ofIncidentType(OFFICE_WORKER, DateRange.singleDay(november(24)), IncidentType.LATE_ARRIVAL, "Traffic jam"))
                .add(Justification.ofEveryIncident(WAITER, new DateRange(november(23), november(25)), "Sick leave")));
    }

    @Test
    void justificationNeedsAReason() {
        assertThrows(MissingRequiredValueException.class,
                () -> Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(november(26)), "  "));
    }
}
