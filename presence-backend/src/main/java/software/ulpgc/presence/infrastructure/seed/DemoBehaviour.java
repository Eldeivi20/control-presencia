package software.ulpgc.presence.infrastructure.seed;

import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

enum DemoBehaviour {
    ON_TIME,
    LATE_ARRIVAL {
        @Override
        LocalDateTime arrivalAt(TimeInterval slot, boolean firstSlotOfTheDay) {
            return firstSlotOfTheDay ? slot.start().plus(LATE_ARRIVAL_DELAY) : super.arrivalAt(slot, false);
        }
    },
    EARLY_DEPARTURE {
        @Override
        LocalDateTime departureAt(TimeInterval slot, boolean lastSlotOfTheDay) {
            return lastSlotOfTheDay ? slot.end().minus(EARLY_DEPARTURE_ADVANCE) : super.departureAt(slot, false);
        }
    },
    ABSENCE {
        @Override
        boolean showsUp() {
            return false;
        }
    };

    private static final Duration ARRIVAL_ADVANCE = Duration.ofMinutes(3);
    private static final Duration DEPARTURE_DELAY = Duration.ofMinutes(2);
    private static final Duration LATE_ARRIVAL_DELAY = Duration.ofMinutes(18);
    private static final Duration EARLY_DEPARTURE_ADVANCE = Duration.ofMinutes(45);
    private static final Map<Integer, DemoBehaviour> BEHAVIOUR_BY_DAYS_AGO = Map.of(
            2, LATE_ARRIVAL,
            5, EARLY_DEPARTURE,
            8, ABSENCE);

    static DemoBehaviour forDaysAgo(int daysAgo) {
        return BEHAVIOUR_BY_DAYS_AGO.getOrDefault(daysAgo, ON_TIME);
    }

    LocalDate dateBefore(LocalDate today) {
        return BEHAVIOUR_BY_DAYS_AGO.entrySet().stream()
                .filter(behaviourOfTheDay -> behaviourOfTheDay.getValue() == this)
                .map(behaviourOfTheDay -> today.minusDays(behaviourOfTheDay.getKey()))
                .findFirst()
                .orElseThrow();
    }

    boolean showsUp() {
        return true;
    }

    LocalDateTime arrivalAt(TimeInterval slot, boolean firstSlotOfTheDay) {
        return slot.start().minus(ARRIVAL_ADVANCE);
    }

    LocalDateTime departureAt(TimeInterval slot, boolean lastSlotOfTheDay) {
        return slot.end().plus(DEPARTURE_DELAY);
    }
}
