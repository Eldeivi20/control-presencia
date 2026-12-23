package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.List;

public interface ListJustificationsUseCase {
    List<Justification> justificationsOf(EmployeeId employeeId);
}
