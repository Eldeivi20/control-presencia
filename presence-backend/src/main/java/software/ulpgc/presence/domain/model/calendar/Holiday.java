package software.ulpgc.presence.domain.model.calendar;

import java.time.LocalDate;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record Holiday(LocalDate date, String name, Optional<String> workCenter) {
    public Holiday {
        date = requirePresent(date, "holiday date");
        name = requireText(name, "holiday name");
        workCenter = requirePresent(workCenter, "holiday work center").map(center -> requireText(center, "holiday work center"));
    }

    public static Holiday forEveryWorkCenter(LocalDate date, String name) {
        return new Holiday(date, name, Optional.empty());
    }

    public static Holiday forWorkCenter(LocalDate date, String name, String workCenter) {
        return new Holiday(date, name, Optional.of(requireText(workCenter, "holiday work center")));
    }

    public boolean isForEveryWorkCenter() {
        return workCenter.isEmpty();
    }

    public boolean appliesTo(String employeeWorkCenter) {
        return workCenter.map(center -> center.equals(employeeWorkCenter)).orElse(true);
    }

    public boolean coincidesWith(Holiday other) {
        return date.equals(other.date) && (isForEveryWorkCenter() || other.isForEveryWorkCenter() || workCenter.equals(other.workCenter));
    }
}
