package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.OnCallScheduleWithoutGuardsException;
import software.ulpgc.presence.domain.exceptions.OverlappingGuardsException;
import software.ulpgc.presence.domain.model.time.TimeIntervals;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record OnCallSchedule(ScheduleId id, String name, List<Guard> guards) implements Schedule {
    public OnCallSchedule {
        id = requirePresent(id, "schedule id");
        name = requireText(name, "schedule name");
        guards = inChronologicalOrder(requirePresent(guards, "guards"));
        if (guards.isEmpty()) throw new OnCallScheduleWithoutGuardsException();
        if (TimeIntervals.anyOverlap(guards.stream().map(Guard::interval).toList())) throw new OverlappingGuardsException();
    }

    @Override
    public ExpectedWorkday expectedWorkdayOn(LocalDate date) {
        return new ExpectedWorkday(date, guards.stream()
                .filter(guard -> guard.startsOn(date))
                .map(Guard::interval)
                .toList());
    }

    @Override
    public boolean restsOnHolidays() {
        return false;
    }

    private static List<Guard> inChronologicalOrder(List<Guard> guards) {
        return guards.stream()
                .sorted(Comparator.comparing(guard -> guard.interval().start()))
                .toList();
    }
}
