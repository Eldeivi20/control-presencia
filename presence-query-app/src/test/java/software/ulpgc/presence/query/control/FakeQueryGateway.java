package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class FakeQueryGateway implements QueryGateway {
    static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);
    static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");
    static final List<EmployeeDailyAttendance> OVERVIEW = List.of(new EmployeeDailyAttendance(OFFICE_WORKER, false, null));
    static final List<ClockEvent> CLOCK_EVENTS = List.of(
            new ClockEvent("event-1", "EMP-001", WEDNESDAY.atTime(8, 18), ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP));
    static final List<Incident> INCIDENTS = List.of(new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 18));
    static final List<AuditEntry> AUDIT_ENTRIES = List.of(
            new AuditEntry(WEDNESDAY.atTime(8, 18, 5), "CLOCK_EVENT_REGISTERED", "EMP-001", "CLOCK_IN at 2026-11-25T08:18 from ATTENDANCE_APP"));

    final List<String> requests = new ArrayList<>();

    @Override
    public boolean isBackendAvailable() {
        return true;
    }

    @Override
    public List<Employee> employees() {
        return List.of(OFFICE_WORKER);
    }

    @Override
    public AttendanceReport attendanceOf(String employeeId, LocalDate from, LocalDate to) {
        requests.add("attendance of " + employeeId + " from " + from + " to " + to);
        return new AttendanceReport(OFFICE_WORKER, from, to, 0, 0, 0, List.of(), List.of());
    }

    @Override
    public List<ClockEvent> clockEventsOf(String employeeId, LocalDate from, LocalDate to) {
        requests.add("clock events of " + employeeId + " from " + from + " to " + to);
        return CLOCK_EVENTS;
    }

    @Override
    public List<Incident> incidentsIn(LocalDate from, LocalDate to, Optional<IncidentType> type) {
        requests.add("incidents from " + from + " to " + to + " of type " + type.map(IncidentType::name).orElse("ANY"));
        return INCIDENTS;
    }

    @Override
    public List<EmployeeDailyAttendance> dailyOverviewOn(LocalDate date) {
        requests.add("overview on " + date);
        return OVERVIEW;
    }

    @Override
    public List<AuditEntry> auditEntriesIn(LocalDate from, LocalDate to) {
        requests.add("audit from " + from + " to " + to);
        return AUDIT_ENTRIES;
    }
}
