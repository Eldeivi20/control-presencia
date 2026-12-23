package software.ulpgc.presence.domain.service;

import software.ulpgc.presence.domain.model.attendance.AttendanceTimeline;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.IncidentJustifications;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.attendance.WorkdayRecord;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkday;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkdays;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class PresenceEvaluator {
    private final PunctualityTolerance tolerance;

    public PresenceEvaluator(PunctualityTolerance tolerance) {
        this.tolerance = requirePresent(tolerance, "punctuality tolerance");
    }

    public DailyAttendance evaluateDay(AttendanceTimeline timeline, ExpectedWorkdays expectations, IncidentJustifications justifications,
                                       LocalDate date, LocalDateTime now) {
        return evaluatePeriod(timeline, expectations, justifications, DateRange.singleDay(date), now).getFirst();
    }

    public List<DailyAttendance> evaluatePeriod(AttendanceTimeline timeline, ExpectedWorkdays expectations, IncidentJustifications justifications,
                                                DateRange period, LocalDateTime now) {
        AttributedWork work = attribute(timeline, new WorkdayAttribution(expectations), now);
        WorkdayEvaluator evaluator = new WorkdayEvaluator(tolerance, justifications, now);
        return period.days()
                .map(expectations::on)
                .map(work::recordOf)
                .map(evaluator::evaluate)
                .toList();
    }

    private static AttributedWork attribute(AttendanceTimeline timeline, WorkdayAttribution attribution, LocalDateTime now) {
        Map<LocalDate, List<TimeInterval>> workedByWorkday = timeline.workedIntervals().stream()
                .collect(Collectors.groupingBy(attribution::workdayOf));
        Map<LocalDate, LocalDateTime> openClockInByWorkday = timeline.openClockIn()
                .map(clockIn -> Map.of(attribution.workdayOfOpenClockIn(clockIn, now), clockIn))
                .orElse(Map.of());
        return new AttributedWork(timeline.employeeId(), workedByWorkday, openClockInByWorkday);
    }

    private record AttributedWork(EmployeeId employeeId,
                                  Map<LocalDate, List<TimeInterval>> workedByWorkday,
                                  Map<LocalDate, LocalDateTime> openClockInByWorkday) {
        WorkdayRecord recordOf(ExpectedWorkday expected) {
            return new WorkdayRecord(
                    employeeId,
                    expected,
                    workedByWorkday.getOrDefault(expected.date(), List.of()),
                    Optional.ofNullable(openClockInByWorkday.get(expected.date())));
        }
    }
}
