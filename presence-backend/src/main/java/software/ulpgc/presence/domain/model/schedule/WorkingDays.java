package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.NoWorkingDaysException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record WorkingDays(Set<DayOfWeek> days) {
    public WorkingDays {
        requirePresent(days, "working days");
        if (days.isEmpty()) throw new NoWorkingDaysException();
        days = Collections.unmodifiableSet(EnumSet.copyOf(days));
    }

    public static WorkingDays of(DayOfWeek firstDay, DayOfWeek... otherDays) {
        return new WorkingDays(EnumSet.of(firstDay, otherDays));
    }

    public static WorkingDays mondayToFriday() {
        return new WorkingDays(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
    }

    public boolean includes(LocalDate date) {
        return days.contains(date.getDayOfWeek());
    }
}
