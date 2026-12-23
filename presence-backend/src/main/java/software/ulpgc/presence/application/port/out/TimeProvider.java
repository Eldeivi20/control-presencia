package software.ulpgc.presence.application.port.out;

import java.time.LocalDateTime;

@FunctionalInterface
public interface TimeProvider {
    LocalDateTime now();
}
