package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.OverlappingShiftsException;
import software.ulpgc.presence.domain.exceptions.RotationWithoutShiftsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeIntervals;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.IntStream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record RotatingShiftSchedule(ScheduleId id, String name, LocalDate cycleStart, List<RotationDay> cycle) implements Schedule {
    public RotatingShiftSchedule {
        id = requirePresent(id, "schedule id");
        name = requireText(name, "schedule name");
        cycleStart = requirePresent(cycleStart, "rotation cycle start");
        cycle = List.copyOf(requirePresent(cycle, "rotation cycle"));
        if (cycle.stream().noneMatch(RotationDay::isWorkingDay)) throw new RotationWithoutShiftsException();
        if (TimeIntervals.anyOverlap(intervalsOfOneCycleAndTheNextDay(cycleStart, cycle))) throw new OverlappingShiftsException();
    }

    public int cycleLength() {
        return cycle.size();
    }

    public RotationDay rotationDayOn(LocalDate date) {
        return cycle.get(Math.floorMod(ChronoUnit.DAYS.between(cycleStart, date), cycle.size()));
    }

    @Override
    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        return rotationDayOn(date).expectedWorkdayOn(date);
    }

    @Override
    public boolean restsOnHolidays() {
        return false;
    }

    private static List<TimeInterval> intervalsOfOneCycleAndTheNextDay(LocalDate cycleStart, List<RotationDay> cycle) {
        return IntStream.rangeClosed(0, cycle.size())
                .mapToObj(offset -> cycle.get(offset % cycle.size()).expectedWorkdayOn(cycleStart.plusDays(offset)))
                .flatMap(workday -> workday.intervals().stream())
                .toList();
    }
}
