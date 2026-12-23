package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ListJustificationsUseCase;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class ListJustificationsService implements ListJustificationsUseCase {
    private final PersonnelFiles personnelFiles;

    public ListJustificationsService(PersonnelFiles personnelFiles) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
    }

    @Override
    public List<Justification> justificationsOf(EmployeeId employeeId) {
        personnelFiles.requireEmployee(employeeId);
        return personnelFiles.justificationsOf(employeeId).justifications();
    }
}
