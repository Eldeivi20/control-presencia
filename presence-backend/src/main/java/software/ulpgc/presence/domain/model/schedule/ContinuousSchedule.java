package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.ContinuousScheduleNeedsOneSlotException;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record ContinuousSchedule(ScheduleId id, String name, WeeklyTimetable timetable) implements Schedule {
    public ContinuousSchedule {
        id = requirePresent(id, "schedule id");
        name = requireText(name, "schedule name");
        timetable = requirePresent(timetable, "continuous schedule timetable");
        if (timetable.slotCount() != 1) throw new ContinuousScheduleNeedsOneSlotException(timetable.slotCount());
    }

    public static ContinuousSchedule of(ScheduleId id, String name, WorkingDays workingDays, TimeSlot workingHours) {
        List<TimeSlot> singleSlot = List.of(requirePresent(workingHours, "continuous schedule working hours"));
        return new ContinuousSchedule(id, name, new WeeklyTimetable(workingDays, singleSlot));
    }

    public TimeSlot workingHours() {
        return timetable.dailySlots().getFirst();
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
