package software.ulpgc.presence.domain.model.schedule;

import java.time.LocalDate;

@FunctionalInterface
public interface ExpectedWorkdays {
    ExpectedWorkday on(LocalDate date);
}
