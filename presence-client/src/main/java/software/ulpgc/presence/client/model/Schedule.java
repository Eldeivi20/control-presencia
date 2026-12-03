package software.ulpgc.presence.client.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public record Schedule(String id,
                       String name,
                       ScheduleType type,
                       List<DayOfWeek> workingDays,
                       List<Slot> slots,
                       LocalDate cycleStart,
                       List<RotationDay> cycle,
                       List<Guard> guards) {

    public static Schedule continuous(String id, String name, List<DayOfWeek> workingDays, Slot workingHours) {
        return new Schedule(id, name, ScheduleType.CONTINUOUS, workingDays, List.of(workingHours), null, null, null);
    }

    public static Schedule split(String id, String name, List<DayOfWeek> workingDays, List<Slot> slots) {
        return new Schedule(id, name, ScheduleType.SPLIT, workingDays, slots, null, null, null);
    }

    public static Schedule rotatingShifts(String id, String name, LocalDate cycleStart, List<RotationDay> cycle) {
        return new Schedule(id, name, ScheduleType.ROTATING_SHIFTS, null, null, cycleStart, cycle, null);
    }

    public static Schedule onCall(String id, String name, List<Guard> guards) {
        return new Schedule(id, name, ScheduleType.ON_CALL, null, null, null, null, guards);
    }
}
