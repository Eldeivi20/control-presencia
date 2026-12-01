package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

public interface QueryAttendanceUseCase {
    AttendanceReport attendanceOf(EmployeeId employeeId, DateRange period);
}
