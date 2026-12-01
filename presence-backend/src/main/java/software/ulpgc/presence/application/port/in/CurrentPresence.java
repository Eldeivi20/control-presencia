package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.employee.Employee;

import java.time.LocalDateTime;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record CurrentPresence(Employee employee, Optional<LocalDateTime> clockedInSince, Optional<DailyAttendance> currentWorkday) {
    public CurrentPresence {
        employee = requirePresent(employee, "present employee");
        clockedInSince = requirePresent(clockedInSince, "clocked in since");
        currentWorkday = requirePresent(currentWorkday, "current workday");
    }

    public boolean isClockedIn() {
        return clockedInSince.isPresent();
    }
}
