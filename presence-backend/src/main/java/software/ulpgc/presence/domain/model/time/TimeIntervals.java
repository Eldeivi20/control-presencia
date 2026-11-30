package software.ulpgc.presence.domain.model.time;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public final class TimeIntervals {
    private TimeIntervals() {
    }

    public static boolean anyOverlap(List<TimeInterval> intervals) {
        List<TimeInterval> chronological = inChronologicalOrder(intervals);
        return IntStream.range(1, chronological.size())
                .anyMatch(index -> chronological.get(index - 1).overlaps(chronological.get(index)));
    }

    public static List<TimeInterval> inChronologicalOrder(List<TimeInterval> intervals) {
        return intervals.stream()
                .sorted(Comparator.comparing(TimeInterval::start))
                .toList();
    }
}
