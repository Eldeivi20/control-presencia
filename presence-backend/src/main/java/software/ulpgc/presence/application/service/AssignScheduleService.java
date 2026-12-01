package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.AssignScheduleUseCase;
import software.ulpgc.presence.application.port.out.AssignmentRepository;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class AssignScheduleService implements AssignScheduleUseCase {
    private final PersonnelFiles personnelFiles;
    private final AssignmentRepository assignments;

    public AssignScheduleService(PersonnelFiles personnelFiles, AssignmentRepository assignments) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.assignments = requirePresent(assignments, "assignment repository");
    }

    @Override
    public ScheduleAssignment assign(ScheduleAssignment assignment) {
        requirePresent(assignment, "schedule assignment");
        personnelFiles.requireEmployee(assignment.employeeId());
        Schedule schedule = personnelFiles.schedule(assignment.scheduleId());
        personnelFiles.planOf(assignment.employeeId()).assign(assignment, schedule);
        assignments.save(assignment);
        return assignment;
    }
}
