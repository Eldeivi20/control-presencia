package software.ulpgc.presence.application.service;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.fakes.InMemoryPresenceSystem;
import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.OverlappingJustificationException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.NEWCOMER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.OFFICE_WORKER;
import static software.ulpgc.presence.application.fakes.InMemoryPresenceSystem.WAITER;

class JustificationUseCasesTest {
    private static final DateRange MONDAY_23_TO_WEDNESDAY_25 = new DateRange(november(23), november(25));
    private static final Justification SICK_LEAVE = Justification.ofIncidentType(OFFICE_WORKER, MONDAY_23_TO_WEDNESDAY_25, IncidentType.ABSENCE, "Sick leave");

    private final InMemoryPresenceSystem system = InMemoryPresenceSystem.withNovemberExamplesAt(LocalDateTime.of(2026, 11, 30, 10, 0));
    private final JustifyIncidentsService justifyIncidents = new JustifyIncidentsService(system.personnelFiles, system.justifications);
    private final ListJustificationsService listJustifications = new ListJustificationsService(system.personnelFiles);
    private final QueryIncidentsService incidents = new QueryIncidentsService(system.personnelFiles, system.evaluator, system.timeProvider);
    private final QueryDailyOverviewService dailyOverview = new QueryDailyOverviewService(system.personnelFiles, system.evaluator, system.timeProvider);

    private static LocalDate november(int day) {
        return LocalDate.of(2026, 11, day);
    }

    @Test
    void justificationsOfAnEmployeeAreListedInOrderOfStart() {
        Justification medicalAppointment = Justification.ofIncidentType(
                OFFICE_WORKER, DateRange.singleDay(november(16)), IncidentType.LATE_ARRIVAL, "Medical appointment");
        justifyIncidents.justify(SICK_LEAVE);
        justifyIncidents.justify(medicalAppointment);
        assertEquals(List.of(medicalAppointment, SICK_LEAVE), listJustifications.justificationsOf(OFFICE_WORKER));
        assertEquals(List.of(), listJustifications.justificationsOf(WAITER));
    }

    @Test
    void justifiedAbsencesCarryTheirReasonInTheIncidentsQuery() {
        justifyIncidents.justify(SICK_LEAVE);
        List<Optional<String>> justificationsOfTheOfficeWorker = incidents.incidentsIn(new DateRange(november(23), november(26)), Optional.empty()).stream()
                .filter(incident -> incident.employeeId().equals(OFFICE_WORKER))
                .map(Incident::justification)
                .toList();
        assertEquals(List.of(Optional.of("Sick leave"), Optional.of("Sick leave"), Optional.of("Sick leave"), Optional.<String>empty()),
                justificationsOfTheOfficeWorker);
    }

    @Test
    void dayWhoseIncidentsAreAllJustifiedIsJustifiedInTheDailyOverview() {
        justifyIncidents.justify(SICK_LEAVE);
        Optional<DailyStatus> officeWorkerOnTuesday = dailyOverview.overviewOn(november(24)).getFirst().attendance().map(DailyAttendance::status);
        assertEquals(Optional.of(DailyStatus.JUSTIFIED), officeWorkerOnTuesday);
    }

    @Test
    void justifyingTheSameIncidentsTwiceIsRejected() {
        justifyIncidents.justify(SICK_LEAVE);
        assertThrows(OverlappingJustificationException.class,
                () -> justifyIncidents.justify(Justification.ofEveryIncident(OFFICE_WORKER, DateRange.singleDay(november(25)), "Strike")));
        assertEquals(List.of(SICK_LEAVE), listJustifications.justificationsOf(OFFICE_WORKER));
    }

    @Test
    void justifyingIncidentsOfAnUnknownEmployeeIsRejected() {
        assertThrows(EmployeeNotFoundException.class,
                () -> justifyIncidents.justify(Justification.ofEveryIncident(new EmployeeId("EMP-999"), MONDAY_23_TO_WEDNESDAY_25, "Strike")));
    }

    @Test
    void justifyingIncidentsOfAnEmployeeWithoutScheduleIsRejected() {
        assertThrows(ScheduleNotAssignedException.class,
                () -> justifyIncidents.justify(Justification.ofEveryIncident(NEWCOMER, MONDAY_23_TO_WEDNESDAY_25, "Strike")));
    }

    @Test
    void justifyingDaysBeyondTheAssignmentPeriodIsRejected() {
        DateRange endOfNovemberAndStartOfDecember = new DateRange(november(28), LocalDate.of(2026, 12, 2));
        assertThrows(DateOutsideAssignmentPeriodException.class,
                () -> justifyIncidents.justify(Justification.ofEveryIncident(OFFICE_WORKER, endOfNovemberAndStartOfDecember, "Holidays")));
    }

    @Test
    void justificationsOfAnUnknownEmployeeCannotBeListed() {
        assertThrows(EmployeeNotFoundException.class, () -> listJustifications.justificationsOf(new EmployeeId("EMP-999")));
    }
}
