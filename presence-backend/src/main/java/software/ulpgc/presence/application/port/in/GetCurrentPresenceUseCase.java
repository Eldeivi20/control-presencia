package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.employee.EmployeeId;

public interface GetCurrentPresenceUseCase {
    CurrentPresence currentPresenceOf(EmployeeId employeeId);
}
