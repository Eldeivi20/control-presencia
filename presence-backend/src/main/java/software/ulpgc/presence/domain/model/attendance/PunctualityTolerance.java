package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.exceptions.NegativeToleranceException;

import java.time.Duration;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record PunctualityTolerance(Duration arrival, Duration departure) {
    public PunctualityTolerance {
        arrival = requireNotNegative(arrival, "arrival tolerance");
        departure = requireNotNegative(departure, "departure tolerance");
    }

    public static PunctualityTolerance ofMinutes(long minutes) {
        return new PunctualityTolerance(Duration.ofMinutes(minutes), Duration.ofMinutes(minutes));
    }

    private static Duration requireNotNegative(Duration tolerance, String toleranceName) {
        if (requirePresent(tolerance, toleranceName).isNegative()) throw new NegativeToleranceException(toleranceName, tolerance);
        return tolerance;
    }
}
