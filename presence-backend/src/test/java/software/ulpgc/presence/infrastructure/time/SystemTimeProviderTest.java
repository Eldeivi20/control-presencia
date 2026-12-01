package software.ulpgc.presence.infrastructure.time;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SystemTimeProviderTest {
    private static final ZoneId CANARY_ISLANDS = ZoneId.of("Atlantic/Canary");

    @Test
    void currentTimeHasNoFractionsOfASecond() {
        assertEquals(0, new SystemTimeProvider(CANARY_ISLANDS).now().getNano());
    }

    @Test
    void currentTimeFollowsTheConfiguredZone() {
        LocalDateTime before = LocalDateTime.now(CANARY_ISLANDS).truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime now = new SystemTimeProvider(CANARY_ISLANDS).now();
        LocalDateTime after = LocalDateTime.now(CANARY_ISLANDS);
        assertFalse(now.isBefore(before));
        assertFalse(now.isAfter(after));
    }
}
