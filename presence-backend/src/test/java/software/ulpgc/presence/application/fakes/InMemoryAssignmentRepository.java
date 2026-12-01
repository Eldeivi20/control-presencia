package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.AssignmentRepository;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import java.util.ArrayList;
import java.util.List;

public class InMemoryAssignmentRepository implements AssignmentRepository {
    private final List<ScheduleAssignment> assignments = new ArrayList<>();

    @Override
    public void save(ScheduleAssignment assignment) {
        assignments.add(assignment);
    }

    @Override
    public List<ScheduleAssignment> findByEmployee(EmployeeId employeeId) {
        return assignments.stream()
                .filter(assignment -> assignment.employeeId().equals(employeeId))
                .toList();
    }
}
