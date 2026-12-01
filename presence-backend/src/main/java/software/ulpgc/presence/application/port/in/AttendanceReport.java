package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record AttendanceReport(Employee employee, DateRange period, List<DailyAttendance> days) {
    public AttendanceReport {
        employee = requirePresent(employee, "reported employee");
        period = requirePresent(period, "reported period");
        days = List.copyOf(requirePresent(days, "reported days"));
    }

    public Duration workedDuration() {
        return totalOf(day -> day.workday().workedDuration());
    }

    public Duration expectedDuration() {
        return totalOf(day -> day.workday().expectedDuration());
    }

    public Duration deviation() {
        return workedDuration().minus(expectedDuration());
    }

    public List<Incident> incidents() {
        return days.stream()
                .flatMap(day -> day.incidents().stream())
                .toList();
    }

    private Duration totalOf(Function<DailyAttendance, Duration> durationOfDay) {
        return days.stream()
                .map(durationOfDay)
                .reduce(Duration.ZERO, Duration::plus);
    }
}
