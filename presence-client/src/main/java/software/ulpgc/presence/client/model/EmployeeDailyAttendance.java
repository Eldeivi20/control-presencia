package software.ulpgc.presence.client.model;

import java.util.Optional;

public record EmployeeDailyAttendance(Employee employee, boolean scheduleAssigned, DailyAttendance attendance) {
    public Optional<DailyAttendance> workday() {
        return Optional.ofNullable(attendance);
    }
}
