package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeIntervals;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record ExpectedWorkday(LocalDate date, List<TimeInterval> intervals, Optional<Holiday> holiday) {
    public ExpectedWorkday {
        date = requirePresent(date, "expected workday date");
        intervals = TimeIntervals.inChronologicalOrder(requirePresent(intervals, "expected workday intervals"));
        holiday = requirePresent(holiday, "expected workday holiday");
    }

    public ExpectedWorkday(LocalDate date, List<TimeInterval> intervals) {
        this(date, intervals, Optional.empty());
    }

    public static ExpectedWorkday restDay(LocalDate date) {
        return new ExpectedWorkday(date, List.of());
    }

    public static ExpectedWorkday holiday(Holiday holiday) {
        return new ExpectedWorkday(requirePresent(holiday, "holiday").date(), List.of(), Optional.of(holiday));
    }

    public boolean isRestDay() {
        return intervals.isEmpty();
    }

    public boolean isHoliday() {
        return holiday.isPresent();
    }

    public Duration expectedDuration() {
        return intervals.stream()
                .map(TimeInterval::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }
}
