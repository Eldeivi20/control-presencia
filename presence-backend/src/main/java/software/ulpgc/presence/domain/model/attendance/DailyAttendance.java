package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record DailyAttendance(WorkdayRecord workday, DailyStatus status, List<Incident> incidents) {
    public DailyAttendance {
        workday = requirePresent(workday, "workday record");
        status = requirePresent(status, "daily status");
        incidents = List.copyOf(requirePresent(incidents, "incidents"));
    }

    public EmployeeId employeeId() {
        return workday.employeeId();
    }

    public LocalDate date() {
        return workday.date();
    }

    public boolean hasIncidents() {
        return !incidents.isEmpty();
    }
}
