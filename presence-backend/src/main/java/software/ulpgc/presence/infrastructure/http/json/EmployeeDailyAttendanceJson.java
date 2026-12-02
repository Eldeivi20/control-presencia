package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.application.port.in.EmployeeDailyAttendance;

public record EmployeeDailyAttendanceJson(EmployeeJson employee, boolean scheduleAssigned, DailyAttendanceJson attendance) {
    public static EmployeeDailyAttendanceJson from(EmployeeDailyAttendance entry) {
        return new EmployeeDailyAttendanceJson(
                EmployeeJson.from(entry.employee()),
                entry.hasScheduleAssigned(),
                entry.attendance().map(DailyAttendanceJson::from).orElse(null));
    }
}
