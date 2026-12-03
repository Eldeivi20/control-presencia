package software.ulpgc.presence.client;

import software.ulpgc.presence.client.model.AttendanceReport;
import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QueryGateway extends PresenceGateway {
    AttendanceReport attendanceOf(String employeeId, LocalDate from, LocalDate to);

    List<ClockEvent> clockEventsOf(String employeeId, LocalDate from, LocalDate to);

    List<Incident> incidentsIn(LocalDate from, LocalDate to, Optional<IncidentType> type);

    List<EmployeeDailyAttendance> dailyOverviewOn(LocalDate date);

    List<AuditEntry> auditEntriesIn(LocalDate from, LocalDate to);
}
