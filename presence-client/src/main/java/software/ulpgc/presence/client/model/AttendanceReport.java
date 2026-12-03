package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.util.List;

public record AttendanceReport(Employee employee,
                               LocalDate from,
                               LocalDate to,
                               long expectedMinutes,
                               long workedMinutes,
                               long deviationMinutes,
                               List<DailyAttendance> days,
                               List<Incident> incidents) {
}
