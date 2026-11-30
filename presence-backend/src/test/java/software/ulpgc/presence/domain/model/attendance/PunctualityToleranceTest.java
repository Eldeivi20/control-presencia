package software.ulpgc.presence.domain.model.attendance;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.NegativeToleranceException;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PunctualityToleranceTest {
    @Test
    void sameMarginAppliesToArrivalsAndDepartures() {
        PunctualityTolerance fiveMinutes = PunctualityTolerance.ofMinutes(5);
        assertEquals(Duration.ofMinutes(5), fiveMinutes.arrival());
        assertEquals(Duration.ofMinutes(5), fiveMinutes.departure());
    }

    @Test
    void negativeToleranceIsRejected() {
        assertThrows(NegativeToleranceException.class,
                () -> new PunctualityTolerance(Duration.ofMinutes(-1), Duration.ZERO));
    }
}
