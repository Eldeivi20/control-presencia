package software.ulpgc.presence.client.model;

import java.time.LocalDateTime;
import java.util.Optional;

public record CurrentPresence(Employee employee, boolean clockedIn, LocalDateTime clockedInSince, DailyAttendance currentWorkday) {
    public Optional<LocalDateTime> openClockIn() {
        return Optional.ofNullable(clockedInSince);
    }

    public Optional<DailyAttendance> workday() {
        return Optional.ofNullable(currentWorkday);
    }
}
