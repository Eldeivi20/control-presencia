package software.ulpgc.presence.domain.model.schedule;

import java.time.LocalDate;

public sealed interface RotationDay permits Shift, RestDay {
    boolean isWorkingDay();

    ExpectedWorkday expectedWorkdayOn(LocalDate date);
}
