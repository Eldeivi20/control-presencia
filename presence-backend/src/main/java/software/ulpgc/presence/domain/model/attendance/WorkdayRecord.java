package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkday;
import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeIntervals;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record WorkdayRecord(EmployeeId employeeId, ExpectedWorkday expected, List<TimeInterval> workedIntervals, Optional<LocalDateTime> openClockIn) {
    public WorkdayRecord {
        employeeId = requirePresent(employeeId, "workday employee id");
        expected = requirePresent(expected, "expected workday");
        workedIntervals = TimeIntervals.inChronologicalOrder(requirePresent(workedIntervals, "worked intervals"));
        openClockIn = requirePresent(openClockIn, "open clock in");
    }

    public LocalDate date() {
        return expected.date();
    }

    public boolean hasWorked() {
        return !workedIntervals.isEmpty();
    }

    public boolean isClockedIn() {
        return openClockIn.isPresent();
    }

    public Duration workedDuration() {
        return workedIntervals.stream()
                .map(TimeInterval::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    public Duration expectedDuration() {
        return expected.expectedDuration();
    }

    public Duration deviation() {
        return workedDuration().minus(expectedDuration());
    }

    public Optional<LocalDateTime> expectedEnd() {
        return expected.intervals().stream()
                .map(TimeInterval::end)
                .max(Comparator.naturalOrder());
    }

    public List<LocalDateTime> arrivalsDuring(TimeInterval slot) {
        Stream<LocalDateTime> closedArrivals = workedIntervalsOverlapping(slot).map(TimeInterval::start);
        return Stream.concat(closedArrivals, openClockInBefore(slot.end()).stream())
                .sorted()
                .toList();
    }

    public boolean isClockedInDuring(TimeInterval slot) {
        return openClockInBefore(slot.end()).isPresent();
    }

    public Optional<LocalDateTime> lastDepartureDuring(TimeInterval slot) {
        return workedIntervalsOverlapping(slot)
                .map(TimeInterval::end)
                .max(Comparator.naturalOrder());
    }

    public List<TimeInterval> workedOutsideExpectedIntervals() {
        return workedIntervals.stream()
                .filter(worked -> expected.intervals().stream().noneMatch(worked::overlaps))
                .toList();
    }

    private Stream<TimeInterval> workedIntervalsOverlapping(TimeInterval slot) {
        return workedIntervals.stream().filter(worked -> worked.overlaps(slot));
    }

    private Optional<LocalDateTime> openClockInBefore(LocalDateTime instant) {
        return openClockIn.filter(clockIn -> clockIn.isBefore(instant));
    }
}
