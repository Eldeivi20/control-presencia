package software.ulpgc.presence.domain.model.schedule;

import java.time.LocalDate;

public record RestDay() implements RotationDay {
    @Override
    public boolean isWorkingDay() {
        return false;
    }

    @Override
    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        return ExpectedWorkday.restDay(date);
    }
}
