package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.LocalDate;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record Guard(LocalDate date, TimeSlot slot) {
    public Guard {
        date = requirePresent(date, "guard date");
        slot = requirePresent(slot, "guard time slot");
    }

    public boolean startsOn(LocalDate day) {
        return date.equals(day);
    }

    public TimeInterval interval() {
        return slot.on(date);
    }
}
