package software.ulpgc.presence.client.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public record DailyAttendance(String employeeId,
                              LocalDate date,
                              DailyStatus status,
                              String holiday,
                              List<Interval> expected,
                              List<Interval> worked,
                              LocalDateTime clockedInSince,
                              long expectedMinutes,
                              long workedMinutes,
                              long deviationMinutes,
                              List<Incident> incidents) {

    public Optional<LocalDateTime> openClockIn() {
        return Optional.ofNullable(clockedInSince);
    }

    public Optional<String> holidayName() {
        return Optional.ofNullable(holiday);
    }
}
