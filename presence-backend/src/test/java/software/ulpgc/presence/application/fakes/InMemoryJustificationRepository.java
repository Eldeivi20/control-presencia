package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.JustificationRepository;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.ArrayList;
import java.util.List;

public class InMemoryJustificationRepository implements JustificationRepository {
    private final List<Justification> justifications = new ArrayList<>();

    @Override
    public void save(Justification justification) {
        justifications.add(justification);
    }

    @Override
    public List<Justification> findByEmployee(EmployeeId employeeId) {
        return justifications.stream()
                .filter(justification -> justification.employeeId().equals(employeeId))
                .toList();
    }
}
