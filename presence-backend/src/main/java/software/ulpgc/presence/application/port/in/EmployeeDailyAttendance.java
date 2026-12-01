package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.employee.Employee;

import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record EmployeeDailyAttendance(Employee employee, Optional<DailyAttendance> attendance) {
    public EmployeeDailyAttendance {
        employee = requirePresent(employee, "employee of the overview");
        attendance = requirePresent(attendance, "daily attendance of the overview");
    }

    public boolean hasScheduleAssigned() {
        return attendance.isPresent();
    }
}
