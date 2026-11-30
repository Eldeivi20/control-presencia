package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeIntervals;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record ExpectedWorkday(LocalDate date, List<TimeInterval> intervals) {
    public ExpectedWorkday {
        date = requirePresent(date, "expected workday date");
        intervals = TimeIntervals.inChronologicalOrder(requirePresent(intervals, "expected workday intervals"));
    }

    public static ExpectedWorkday restDay(LocalDate date) {
        return new ExpectedWorkday(date, List.of());
    }

    public boolean isRestDay() {
        return intervals.isEmpty();
    }

    public Duration expectedDuration() {
        return intervals.stream()
                .map(TimeInterval::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }
}
