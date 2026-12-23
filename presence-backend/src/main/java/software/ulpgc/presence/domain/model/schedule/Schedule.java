package software.ulpgc.presence.domain.model.schedule;

import java.time.LocalDate;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingShiftSchedule, OnCallSchedule {
    ScheduleId id();

    String name();

    ExpectedWorkday expectedWorkdayOn(LocalDate date);

    boolean restsOnHolidays();
}
