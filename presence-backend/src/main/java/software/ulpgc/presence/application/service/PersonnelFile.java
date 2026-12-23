package software.ulpgc.presence.application.service;

import software.ulpgc.presence.domain.model.attendance.AttendanceTimeline;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.IncidentJustifications;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.schedule.SchedulePlan;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import java.time.LocalDateTime;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record PersonnelFile(Employee employee, AttendanceTimeline timeline, SchedulePlan plan) {
    public PersonnelFile {
        employee = requirePresent(employee, "personnel file employee");
        timeline = requirePresent(timeline, "personnel file timeline");
        plan = requirePresent(plan, "personnel file schedule plan");
    }

    public List<DailyAttendance> attendanceIn(DateRange period, PresenceEvaluator evaluator, LocalDateTime now) {
        return evaluator.evaluatePeriod(timeline, plan, IncidentJustifications.none(), period, now);
    }

    public List<DailyAttendance> scheduledAttendanceIn(DateRange period, PresenceEvaluator evaluator, LocalDateTime now) {
        return attendanceIn(period, evaluator, now).stream()
                .filter(day -> plan.covers(day.date()))
                .toList();
    }
}
