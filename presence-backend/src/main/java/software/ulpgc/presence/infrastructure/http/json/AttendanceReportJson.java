package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.application.port.in.AttendanceReport;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.util.List;

public record AttendanceReportJson(EmployeeJson employee,
                                   String from,
                                   String to,
                                   long expectedMinutes,
                                   long workedMinutes,
                                   long deviationMinutes,
                                   List<DailyAttendanceJson> days,
                                   List<IncidentJson> incidents) {

    public static AttendanceReportJson from(AttendanceReport report) {
        return new AttendanceReportJson(
                EmployeeJson.from(report.employee()),
                report.period().start().toString(),
                report.period().end().toString(),
                HttpValues.minutesOf(report.expectedDuration()),
                HttpValues.minutesOf(report.workedDuration()),
                HttpValues.minutesOf(report.deviation()),
                report.days().stream().map(DailyAttendanceJson::from).toList(),
                report.incidents().stream().map(IncidentJson::from).toList());
    }
}
