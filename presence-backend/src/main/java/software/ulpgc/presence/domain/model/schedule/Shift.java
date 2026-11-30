package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalDate;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record Shift(String name, TimeSlot slot) implements RotationDay {
    public Shift {
        name = requireText(name, "shift name");
        slot = requirePresent(slot, "shift time slot");
    }

    @Override
    public boolean isWorkingDay() {
        return true;
    }

    @Override
    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        return new ExpectedWorkday(date, List.of(slot.on(date)));
    }
}
