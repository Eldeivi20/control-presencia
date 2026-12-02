package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.domain.model.schedule.OnCallSchedule;
import software.ulpgc.presence.domain.model.schedule.RotatingShiftSchedule;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WeeklyTimetable;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

public record ScheduleJson(String id,
                           String name,
                           String type,
                           List<String> workingDays,
                           List<SlotJson> slots,
                           String cycleStart,
                           List<RotationDayJson> cycle,
                           List<GuardJson> guards) {

    public enum Type {
        CONTINUOUS,
        SPLIT,
        ROTATING_SHIFTS,
        ON_CALL
    }

    public static ScheduleJson from(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule continuous -> weekly(continuous, Type.CONTINUOUS, continuous.timetable());
            case SplitSchedule split -> weekly(split, Type.SPLIT, split.timetable());
            case RotatingShiftSchedule rotating -> new ScheduleJson(
                    rotating.id().value(), rotating.name(), Type.ROTATING_SHIFTS.name(), null, null,
                    rotating.cycleStart().toString(), rotating.cycle().stream().map(RotationDayJson::from).toList(), null);
            case OnCallSchedule onCall -> new ScheduleJson(
                    onCall.id().value(), onCall.name(), Type.ON_CALL.name(), null, null,
                    null, null, onCall.guards().stream().map(GuardJson::from).toList());
        };
    }

    public Schedule toSchedule() {
        ScheduleId scheduleId = new ScheduleId(id);
        return switch (HttpValues.enumValue(Type.class, type, "schedule type")) {
            case CONTINUOUS -> new ContinuousSchedule(scheduleId, name, timetable());
            case SPLIT -> new SplitSchedule(scheduleId, name, timetable());
            case ROTATING_SHIFTS -> new RotatingShiftSchedule(scheduleId, name, HttpValues.date(cycleStart, "cycleStart"),
                    HttpValues.required(cycle, "cycle").stream().map(RotationDayJson::toRotationDay).toList());
            case ON_CALL -> new OnCallSchedule(scheduleId, name,
                    HttpValues.required(guards, "guards").stream().map(GuardJson::toGuard).toList());
        };
    }

    private static ScheduleJson weekly(Schedule schedule, Type type, WeeklyTimetable timetable) {
        return new ScheduleJson(
                schedule.id().value(),
                schedule.name(),
                type.name(),
                timetable.workingDays().days().stream().map(DayOfWeek::name).toList(),
                timetable.dailySlots().stream().map(SlotJson::from).toList(),
                null, null, null);
    }

    private WeeklyTimetable timetable() {
        WorkingDays days = new WorkingDays(HttpValues.required(workingDays, "workingDays").stream()
                .map(day -> HttpValues.enumValue(DayOfWeek.class, day, "working day"))
                .collect(Collectors.toSet()));
        return new WeeklyTimetable(days, HttpValues.required(slots, "slots").stream().map(SlotJson::toTimeSlot).toList());
    }
}
