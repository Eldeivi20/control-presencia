package software.ulpgc.presence.domain.service;

import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.Incident;
import software.ulpgc.presence.domain.model.attendance.IncidentJustifications;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.attendance.WorkdayRecord;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class WorkdayEvaluator {
    private final PunctualityTolerance tolerance;
    private final IncidentJustifications justifications;
    private final LocalDateTime now;

    public WorkdayEvaluator(PunctualityTolerance tolerance, IncidentJustifications justifications, LocalDateTime now) {
        this.tolerance = requirePresent(tolerance, "punctuality tolerance");
        this.justifications = requirePresent(justifications, "incident justifications");
        this.now = requirePresent(now, "evaluation instant");
    }

    public DailyAttendance evaluate(WorkdayRecord workday) {
        List<Incident> incidents = incidentsOf(workday).stream()
                .map(justifications::applyTo)
                .toList();
        return new DailyAttendance(workday, statusOf(workday, incidents), incidents);
    }

    private List<Incident> incidentsOf(WorkdayRecord workday) {
        return Stream.of(
                        workday.expected().intervals().stream().flatMap(slot -> incidentsDuring(slot, workday)),
                        workOutsideSchedule(workday),
                        pendingClockOut(workday))
                .flatMap(Function.identity())
                .toList();
    }

    private DailyStatus statusOf(WorkdayRecord workday, List<Incident> incidents) {
        if (workday.isClockedIn()) return isClockOutOverdue(workday) ? DailyStatus.PENDING_CLOCK_OUT : DailyStatus.PRESENT;
        if (workday.hasWorked()) return incidents.isEmpty() ? DailyStatus.COMPLIANT : unlessAllJustified(incidents, DailyStatus.WITH_INCIDENTS);
        if (workday.expected().isHoliday()) return DailyStatus.HOLIDAY;
        if (workday.expected().isRestDay()) return DailyStatus.REST_DAY;
        return anySlotIsDue(workday) ? unlessAllJustified(incidents, DailyStatus.ABSENT) : DailyStatus.NOT_STARTED;
    }

    private static DailyStatus unlessAllJustified(List<Incident> incidents, DailyStatus statusWithUnjustifiedIncidents) {
        return incidents.stream().allMatch(Incident::isJustified) ? DailyStatus.JUSTIFIED : statusWithUnjustifiedIncidents;
    }

    private Stream<Incident> incidentsDuring(TimeInterval slot, WorkdayRecord workday) {
        if (!isDue(slot)) return Stream.empty();
        List<LocalDateTime> arrivals = workday.arrivalsDuring(slot);
        if (arrivals.isEmpty()) return Stream.of(incident(workday, IncidentType.ABSENCE, slot.duration()));
        return Stream.concat(lateArrival(slot, arrivals.getFirst(), workday), earlyDeparture(slot, workday));
    }

    private Stream<Incident> lateArrival(TimeInterval slot, LocalDateTime firstArrival, WorkdayRecord workday) {
        Duration delay = Duration.between(slot.start(), firstArrival);
        if (!exceeds(delay, tolerance.arrival())) return Stream.empty();
        return Stream.of(incident(workday, IncidentType.LATE_ARRIVAL, delay));
    }

    private Stream<Incident> earlyDeparture(TimeInterval slot, WorkdayRecord workday) {
        if (workday.isClockedInDuring(slot) || now.isBefore(slot.end())) return Stream.empty();
        return workday.lastDepartureDuring(slot)
                .map(lastDeparture -> Duration.between(lastDeparture, slot.end()))
                .filter(earliness -> exceeds(earliness, tolerance.departure()))
                .map(earliness -> incident(workday, IncidentType.EARLY_DEPARTURE, earliness))
                .stream();
    }

    private Stream<Incident> workOutsideSchedule(WorkdayRecord workday) {
        return workday.workedOutsideExpectedIntervals().stream()
                .map(worked -> incident(workday, IncidentType.WORK_OUTSIDE_SCHEDULE, worked.duration()));
    }

    private Stream<Incident> pendingClockOut(WorkdayRecord workday) {
        if (!isClockOutOverdue(workday)) return Stream.empty();
        return Stream.of(Incident.withoutDeviation(workday.employeeId(), workday.date(), IncidentType.MISSING_CLOCK_OUT));
    }

    private boolean isClockOutOverdue(WorkdayRecord workday) {
        return workday.isClockedIn() && now.isAfter(latestOnTimeClockOut(workday));
    }

    private LocalDateTime latestOnTimeClockOut(WorkdayRecord workday) {
        LocalDateTime expectedEnd = workday.expectedEnd().orElse(workday.date().plusDays(1).atStartOfDay());
        return expectedEnd.plus(tolerance.departure());
    }

    private boolean anySlotIsDue(WorkdayRecord workday) {
        return workday.expected().intervals().stream().anyMatch(this::isDue);
    }

    private boolean isDue(TimeInterval slot) {
        return now.isAfter(slot.start().plus(tolerance.arrival()));
    }

    private static boolean exceeds(Duration duration, Duration tolerance) {
        return duration.compareTo(tolerance) > 0;
    }

    private static Incident incident(WorkdayRecord workday, IncidentType type, Duration deviation) {
        return new Incident(workday.employeeId(), workday.date(), type, deviation);
    }
}
