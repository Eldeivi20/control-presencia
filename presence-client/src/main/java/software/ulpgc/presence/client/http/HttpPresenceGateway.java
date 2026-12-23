package software.ulpgc.presence.client.http;

import com.google.gson.reflect.TypeToken;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.BackendAddress;
import software.ulpgc.presence.client.BackendException;
import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.Schedule;

import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class HttpPresenceGateway implements AttendanceGateway, QueryGateway, AdministrationGateway {
    private static final Type EMPLOYEES = listOf(Employee.class);
    private static final Type SCHEDULES = listOf(Schedule.class);
    private static final Type ASSIGNMENTS = listOf(Assignment.class);
    private static final Type CLOCK_EVENTS = listOf(ClockEvent.class);
    private static final Type INCIDENTS = listOf(Incident.class);
    private static final Type DAILY_OVERVIEW = listOf(EmployeeDailyAttendance.class);
    private static final Type AUDIT_ENTRIES = listOf(AuditEntry.class);
    private static final Type HOLIDAYS = listOf(Holiday.class);
    private static final Type JUSTIFICATIONS = listOf(Justification.class);

    private final JsonHttpClient client;

    public HttpPresenceGateway(BackendAddress address) {
        this.client = new JsonHttpClient(address.baseUri());
    }

    @Override
    public boolean isBackendAvailable() {
        try {
            return client.<HealthResponse>get("/health", HealthResponse.class).isUp();
        } catch (BackendException exception) {
            return false;
        }
    }

    @Override
    public List<Employee> employees() {
        return client.get("/employees", EMPLOYEES);
    }

    @Override
    public ClockEvent clock(String employeeId, ClockEventType type, ClockEventOrigin origin) {
        return client.post(employeePath(employeeId, "/clock-events"), new ClockEventPayload(type, origin, null), ClockEvent.class);
    }

    @Override
    public ClockEvent clockAt(String employeeId, ClockEventType type, ClockEventOrigin origin, LocalDateTime occurredAt) {
        return client.post(employeePath(employeeId, "/clock-events"), new ClockEventPayload(type, origin, occurredAt), ClockEvent.class);
    }

    @Override
    public CurrentPresence currentPresenceOf(String employeeId) {
        return client.get(employeePath(employeeId, "/presence"), CurrentPresence.class);
    }

    @Override
    public AttendanceReport attendanceOf(String employeeId, LocalDate from, LocalDate to) {
        return client.get(employeePath(employeeId, "/attendance") + period(from, to), AttendanceReport.class);
    }

    @Override
    public List<ClockEvent> clockEventsOf(String employeeId, LocalDate from, LocalDate to) {
        return client.get(employeePath(employeeId, "/clock-events") + period(from, to), CLOCK_EVENTS);
    }

    @Override
    public List<Incident> incidentsIn(LocalDate from, LocalDate to, Optional<IncidentType> type) {
        String typeFilter = type.map(wanted -> "&type=" + wanted.name()).orElse("");
        return client.get("/incidents" + period(from, to) + typeFilter, INCIDENTS);
    }

    @Override
    public List<EmployeeDailyAttendance> dailyOverviewOn(LocalDate date) {
        return client.get("/presence?date=" + date, DAILY_OVERVIEW);
    }

    @Override
    public List<AuditEntry> auditEntriesIn(LocalDate from, LocalDate to) {
        return client.get("/audit" + period(from, to), AUDIT_ENTRIES);
    }

    @Override
    public Employee registerEmployee(Employee employee) {
        return client.post("/employees", employee, Employee.class);
    }

    @Override
    public List<Schedule> schedules() {
        return client.get("/schedules", SCHEDULES);
    }

    @Override
    public Schedule defineSchedule(Schedule schedule) {
        return client.post("/schedules", schedule, Schedule.class);
    }

    @Override
    public List<Assignment> assignmentsOf(String employeeId) {
        return client.get(employeePath(employeeId, "/assignments"), ASSIGNMENTS);
    }

    @Override
    public Assignment assignSchedule(String employeeId, String scheduleId, LocalDate from, LocalDate to) {
        return client.post(employeePath(employeeId, "/assignments"), new AssignmentPayload(scheduleId, from, to), Assignment.class);
    }

    @Override
    public List<Holiday> holidays() {
        return client.get("/holidays", HOLIDAYS);
    }

    @Override
    public Holiday declareHoliday(Holiday holiday) {
        return client.post("/holidays", holiday, Holiday.class);
    }

    @Override
    public List<Justification> justificationsOf(String employeeId) {
        return client.get(employeePath(employeeId, "/justifications"), JUSTIFICATIONS);
    }

    @Override
    public Justification justifyIncidents(Justification justification) {
        return client.post(employeePath(justification.employeeId(), "/justifications"), JustificationPayload.of(justification), Justification.class);
    }

    private static String employeePath(String employeeId, String resource) {
        return "/employees/" + URLEncoder.encode(employeeId, StandardCharsets.UTF_8).replace("+", "%20") + resource;
    }

    private static String period(LocalDate from, LocalDate to) {
        return "?from=" + from + "&to=" + to;
    }

    private static Type listOf(Class<?> elementType) {
        return TypeToken.getParameterized(List.class, elementType).getType();
    }
}
