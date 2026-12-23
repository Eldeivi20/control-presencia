package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import java.util.List;

public interface AssignmentRepository {
    void save(ScheduleAssignment assignment);

    List<ScheduleAssignment> findByEmployee(EmployeeId employeeId);
}
