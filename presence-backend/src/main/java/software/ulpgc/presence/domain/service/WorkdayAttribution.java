package software.ulpgc.presence.domain.service;

import software.ulpgc.presence.domain.model.schedule.ExpectedWorkdays;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class WorkdayAttribution {
    private static final Duration LONGEST_WORKDAY = Duration.ofHours(24);

    private final ExpectedWorkdays expectations;

    public WorkdayAttribution(ExpectedWorkdays expectations) {
        this.expectations = requirePresent(expectations, "expected workdays");
    }

    public LocalDate workdayOf(TimeInterval workedPeriod) {
        LocalDate clockInDay = workedPeriod.start().toLocalDate();
        return Stream.of(clockInDay.minusDays(1), clockInDay, clockInDay.plusDays(1))
                .filter(day -> overlapWithExpectedWork(day, workedPeriod).isPositive())
                .max(Comparator.comparing(day -> overlapWithExpectedWork(day, workedPeriod)))
                .orElse(clockInDay);
    }

    public LocalDate workdayOfOpenClockIn(LocalDateTime clockIn, LocalDateTime now) {
        if (!now.isAfter(clockIn)) return clockIn.toLocalDate();
        LocalDateTime longestPossibleEnd = clockIn.plus(LONGEST_WORKDAY);
        LocalDateTime workedSoFarUntil = now.isBefore(longestPossibleEnd) ? now : longestPossibleEnd;
        return workdayOf(new TimeInterval(clockIn, workedSoFarUntil));
    }

    private Duration overlapWithExpectedWork(LocalDate day, TimeInterval workedPeriod) {
        return expectations.on(day).intervals().stream()
                .map(workedPeriod::overlapWith)
                .reduce(Duration.ZERO, Duration::plus);
    }
}
