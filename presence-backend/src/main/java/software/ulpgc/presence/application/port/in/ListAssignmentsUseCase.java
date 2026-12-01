package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import java.util.List;

public interface ListAssignmentsUseCase {
    List<ScheduleAssignment> assignmentsOf(EmployeeId employeeId);
}
