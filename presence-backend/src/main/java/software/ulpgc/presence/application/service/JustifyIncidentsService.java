package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.JustifyIncidentsUseCase;
import software.ulpgc.presence.application.port.out.JustificationRepository;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class JustifyIncidentsService implements JustifyIncidentsUseCase {
    private final PersonnelFiles personnelFiles;
    private final JustificationRepository justifications;

    public JustifyIncidentsService(PersonnelFiles personnelFiles, JustificationRepository justifications) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.justifications = requirePresent(justifications, "justification repository");
    }

    @Override
    public Justification justify(Justification justification) {
        requirePresent(justification, "justification");
        EmployeeId employeeId = justification.employeeId();
        personnelFiles.requireEmployee(employeeId);
        personnelFiles.planOf(employeeId).requireCoverageOf(justification.period());
        personnelFiles.justificationsOf(employeeId).add(justification);
        justifications.save(justification);
        return justification;
    }
}
