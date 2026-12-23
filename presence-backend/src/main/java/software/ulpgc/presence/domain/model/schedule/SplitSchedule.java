package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.SplitScheduleNeedsTwoSlotsException;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record SplitSchedule(ScheduleId id, String name, WeeklyTimetable timetable) implements Schedule {
    private static final int MINIMUM_SLOTS = 2;

    public SplitSchedule {
        id = requirePresent(id, "schedule id");
        name = requireText(name, "schedule name");
        timetable = requirePresent(timetable, "split schedule timetable");
        if (timetable.slotCount() < MINIMUM_SLOTS) throw new SplitScheduleNeedsTwoSlotsException(timetable.slotCount());
    }

    public static SplitSchedule of(ScheduleId id, String name, WorkingDays workingDays, List<TimeSlot> dailySlots) {
        return new SplitSchedule(id, name, new WeeklyTimetable(workingDays, dailySlots));
    }

    public List<TimeSlot> dailySlots() {
        return timetable.dailySlots();
    }

    @Override
    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        return timetable.expectedWorkdayOn(date);
    }

    @Override
    public boolean restsOnHolidays() {
        return true;
    }
}
