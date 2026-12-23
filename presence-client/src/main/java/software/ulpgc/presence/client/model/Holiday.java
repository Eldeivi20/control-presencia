package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.util.Optional;

public record Holiday(LocalDate date, String name, String workCenter) {
    public static Holiday forEveryWorkCenter(LocalDate date, String name) {
        return new Holiday(date, name, null);
    }

    public static Holiday forWorkCenter(LocalDate date, String name, String workCenter) {
        return new Holiday(date, name, workCenter);
    }

    public Optional<String> localWorkCenter() {
        return Optional.ofNullable(workCenter);
    }
}
