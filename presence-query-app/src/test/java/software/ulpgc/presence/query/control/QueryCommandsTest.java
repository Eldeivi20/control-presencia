package software.ulpgc.presence.query.control;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.query.control.FakeQueryGateway.AUDIT_ENTRIES;
import static software.ulpgc.presence.query.control.FakeQueryGateway.CLOCK_EVENTS;
import static software.ulpgc.presence.query.control.FakeQueryGateway.INCIDENTS;
import static software.ulpgc.presence.query.control.FakeQueryGateway.OFFICE_WORKER;
import static software.ulpgc.presence.query.control.FakeQueryGateway.OVERVIEW;

class QueryCommandsTest {
    private final FakeQueryGateway gateway = new FakeQueryGateway();
    private final RecordingScreen screen = new RecordingScreen();

    @Test
    void dailyOverviewOfTheSelectedDayIsShown() {
        new ShowDailyOverviewCommand(gateway, screen, screen).execute();
        assertEquals(List.of("overview on 2026-11-25"), gateway.requests);
        assertEquals(List.of(OVERVIEW), screen.shown);
    }

    @Test
    void attendanceReportOfTheSelectedEmployeeAndPeriodIsShown() {
        new ShowAttendanceReportCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of("attendance of EMP-001 from 2026-11-12 to 2026-11-25"), gateway.requests);
        assertEquals(OFFICE_WORKER, ((AttendanceReport) screen.shown.getFirst()).employee());
    }

    @Test
    void attendanceReportNeedsASelectedEmployee() {
        screen.selectedEmployee = Optional.empty();
        new ShowAttendanceReportCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of(SpanishTexts.NO_EMPLOYEE_SELECTED), screen.problems);
    }

    @Test
    void clockEventsOfTheSelectedEmployeeAndPeriodAreShown() {
        new ShowClockEventsCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of("clock events of EMP-001 from 2026-11-12 to 2026-11-25"), gateway.requests);
        assertEquals(List.of(CLOCK_EVENTS), screen.shown);
    }

    @Test
    void clockEventsNeedASelectedEmployee() {
        screen.selectedEmployee = Optional.empty();
        new ShowClockEventsCommand(gateway, screen, screen, screen, screen).execute();
        assertEquals(List.of(), gateway.requests);
        assertEquals(List.of(SpanishTexts.NO_EMPLOYEE_SELECTED), screen.problems);
    }

    @Test
    void incidentsOfEveryTypeAreShownWithTheEmployeesTheyBelongTo() {
        new ShowIncidentsCommand(gateway, screen, screen, screen).execute();
        assertEquals(List.of("incidents from 2026-11-12 to 2026-11-25 of type ANY"), gateway.requests);
        assertEquals(List.of(INCIDENTS, List.of(OFFICE_WORKER)), screen.shown);
    }

    @Test
    void incidentsCanBeLimitedToOneType() {
        screen.selectedIncidentType = Optional.of(IncidentType.ABSENCE);
        new ShowIncidentsCommand(gateway, screen, screen, screen).execute();
        assertEquals(List.of("incidents from 2026-11-12 to 2026-11-25 of type ABSENCE"), gateway.requests);
    }

    @Test
    void auditEntriesOfThePeriodAreShown() {
        new ShowAuditTrailCommand(gateway, screen, screen).execute();
        assertEquals(List.of("audit from 2026-11-12 to 2026-11-25"), gateway.requests);
        assertEquals(List.of(AUDIT_ENTRIES), screen.shown);
    }
}
