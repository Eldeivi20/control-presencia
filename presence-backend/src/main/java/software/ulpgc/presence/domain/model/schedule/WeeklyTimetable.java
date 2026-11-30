package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.exceptions.OverlappingTimeSlotsException;
import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeIntervals;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record WeeklyTimetable(WorkingDays workingDays, List<TimeSlot> dailySlots) {
    public WeeklyTimetable {
        workingDays = requirePresent(workingDays, "working days");
        dailySlots = inOrderOfStart(requirePresent(dailySlots, "daily time slots"));
        if (dailySlots.isEmpty()) throw new MissingRequiredValueException("daily time slots");
        if (TimeIntervals.anyOverlap(placedOnTwoConsecutiveDays(dailySlots))) throw new OverlappingTimeSlotsException();
    }

    public int slotCount() {
        return dailySlots.size();
    }

    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        if (!workingDays.includes(date)) return ExpectedWorkday.restDay(date);
        return new ExpectedWorkday(date, placedOn(date, dailySlots));
    }

    private static List<TimeSlot> inOrderOfStart(List<TimeSlot> slots) {
        return slots.stream()
                .sorted(Comparator.comparing(TimeSlot::start))
                .toList();
    }

    private static List<TimeInterval> placedOnTwoConsecutiveDays(List<TimeSlot> slots) {
        LocalDate anyDay = LocalDate.EPOCH;
        return Stream.concat(placedOn(anyDay, slots).stream(), Stream.of(slots.getFirst().on(anyDay.plusDays(1))))
                .toList();
    }

    private static List<TimeInterval> placedOn(LocalDate date, List<TimeSlot> slots) {
        return slots.stream()
                .map(slot -> slot.on(date))
                .toList();
    }
}
