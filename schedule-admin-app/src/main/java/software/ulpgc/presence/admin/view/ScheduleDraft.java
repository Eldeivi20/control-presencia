package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.ScheduleType;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.admin.view.ScheduleNotation.cycleIn;
import static software.ulpgc.presence.admin.view.ScheduleNotation.guardsIn;
import static software.ulpgc.presence.admin.view.ScheduleNotation.slotsIn;

public record ScheduleDraft(ScheduleType type,
                            String id,
                            String name,
                            List<DayOfWeek> workingDays,
                            String slots,
                            LocalDate cycleStart,
                            String cycle,
                            String guards) {

    public Schedule toSchedule() {
        return switch (type) {
            case CONTINUOUS, SPLIT -> new Schedule(id.strip(), name.strip(), type, workingDays, slotsIn(slots), null, null, null);
            case ROTATING_SHIFTS -> Schedule.rotatingShifts(id.strip(), name.strip(), cycleStart, cycleIn(cycle));
            case ON_CALL -> Schedule.onCall(id.strip(), name.strip(), guardsIn(guards));
        };
    }
}
