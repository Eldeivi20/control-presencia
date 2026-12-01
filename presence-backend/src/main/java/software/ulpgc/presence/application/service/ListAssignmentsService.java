package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ListAssignmentsUseCase;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class ListAssignmentsService implements ListAssignmentsUseCase {
    private final PersonnelFiles personnelFiles;

    public ListAssignmentsService(PersonnelFiles personnelFiles) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
    }

    @Override
    public List<ScheduleAssignment> assignmentsOf(EmployeeId employeeId) {
        personnelFiles.requireEmployee(employeeId);
        return personnelFiles.planOf(employeeId).assignments();
    }
}
