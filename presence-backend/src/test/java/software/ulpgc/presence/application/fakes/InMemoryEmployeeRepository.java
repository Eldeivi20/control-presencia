package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.EmployeeRepository;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryEmployeeRepository implements EmployeeRepository {
    private final Map<EmployeeId, Employee> employeesById = new LinkedHashMap<>();

    @Override
    public void save(Employee employee) {
        employeesById.put(employee.id(), employee);
    }

    @Override
    public Optional<Employee> findById(EmployeeId employeeId) {
        return Optional.ofNullable(employeesById.get(employeeId));
    }

    @Override
    public List<Employee> findAll() {
        return List.copyOf(employeesById.values());
    }
}
