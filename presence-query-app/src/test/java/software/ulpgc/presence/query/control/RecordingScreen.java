package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.query.view.AttendanceReportDisplay;
import software.ulpgc.presence.query.view.AuditTrailDisplay;
import software.ulpgc.presence.query.view.ClockEventsDisplay;
import software.ulpgc.presence.query.view.DailyOverviewDisplay;
import software.ulpgc.presence.query.view.DaySelection;
import software.ulpgc.presence.query.view.IncidentTypeSelection;
import software.ulpgc.presence.query.view.IncidentsDisplay;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.query.control.FakeQueryGateway.WEDNESDAY;

class RecordingScreen implements EmployeeSelection, DaySelection, PeriodSelection, IncidentTypeSelection, FeedbackDisplay,
        DailyOverviewDisplay, AttendanceReportDisplay, ClockEventsDisplay, IncidentsDisplay, AuditTrailDisplay {
    Optional<String> selectedEmployee = Optional.of("EMP-001");
    LocalDate selectedDay = WEDNESDAY;
    DateRange selectedPeriod = DateRange.twoWeeksEndingOn(WEDNESDAY);
    Optional<IncidentType> selectedIncidentType = Optional.empty();
    final List<String> problems = new ArrayList<>();
    final List<Object> shown = new ArrayList<>();

    @Override
    public Optional<String> selectedEmployeeId() {
        return selectedEmployee;
    }

    @Override
    public LocalDate selectedDay() {
        return selectedDay;
    }

    @Override
    public DateRange selectedPeriod() {
        return selectedPeriod;
    }

    @Override
    public Optional<IncidentType> selectedIncidentType() {
        return selectedIncidentType;
    }

    @Override
    public void showBackendAvailability(boolean available) {
    }

    @Override
    public void showProblem(String message) {
        problems.add(message);
    }

    @Override
    public void showDailyOverview(List<EmployeeDailyAttendance> overview) {
        shown.add(overview);
    }

    @Override
    public void showAttendanceReport(AttendanceReport report) {
        shown.add(report);
    }

    @Override
    public void showClockEvents(List<ClockEvent> clockEvents) {
        shown.add(clockEvents);
    }

    @Override
    public void showIncidents(List<Incident> incidents, List<Employee> employees) {
        shown.add(incidents);
        shown.add(employees);
    }

    @Override
    public void showAuditEntries(List<AuditEntry> entries) {
        shown.add(entries);
    }
}
