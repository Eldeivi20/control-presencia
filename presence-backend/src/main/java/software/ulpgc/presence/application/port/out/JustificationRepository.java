package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.List;

public interface JustificationRepository {
    void save(Justification justification);

    List<Justification> findByEmployee(EmployeeId employeeId);
}
