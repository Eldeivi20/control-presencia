package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.WorkdayRecord;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.util.List;

public record DailyAttendanceJson(String employeeId,
                                  String date,
                                  String status,
                                  String holiday,
                                  List<IntervalJson> expected,
                                  List<IntervalJson> worked,
                                  String clockedInSince,
                                  long expectedMinutes,
                                  long workedMinutes,
                                  long deviationMinutes,
                                  List<IncidentJson> incidents) {

    public static DailyAttendanceJson from(DailyAttendance attendance) {
        WorkdayRecord workday = attendance.workday();
        return new DailyAttendanceJson(
                workday.employeeId().value(),
                workday.date().toString(),
                attendance.status().name(),
                workday.expected().holiday().map(Holiday::name).orElse(null),
                workday.expected().intervals().stream().map(IntervalJson::from).toList(),
                workday.workedIntervals().stream().map(IntervalJson::from).toList(),
                workday.openClockIn().map(HttpValues::text).orElse(null),
                HttpValues.minutesOf(workday.expectedDuration()),
                HttpValues.minutesOf(workday.workedDuration()),
                HttpValues.minutesOf(workday.deviation()),
                attendance.incidents().stream().map(IncidentJson::from).toList());
    }
}
