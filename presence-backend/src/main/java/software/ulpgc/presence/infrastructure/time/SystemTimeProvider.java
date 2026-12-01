package software.ulpgc.presence.infrastructure.time;

import software.ulpgc.presence.application.port.out.TimeProvider;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SystemTimeProvider implements TimeProvider {
    private final ZoneId zone;

    public SystemTimeProvider(ZoneId zone) {
        this.zone = requirePresent(zone, "time zone");
    }

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now(zone).truncatedTo(ChronoUnit.SECONDS);
    }
}
