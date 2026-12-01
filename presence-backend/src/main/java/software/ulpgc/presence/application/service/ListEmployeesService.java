package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ListEmployeesUseCase;
import software.ulpgc.presence.application.port.out.EmployeeRepository;
import software.ulpgc.presence.domain.model.employee.Employee;

import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class ListEmployeesService implements ListEmployeesUseCase {
    private final EmployeeRepository employees;

    public ListEmployeesService(EmployeeRepository employees) {
        this.employees = requirePresent(employees, "employee repository");
    }

    @Override
    public List<Employee> listEmployees() {
        return employees.findAll().stream()
                .sorted(Comparator.comparing(employee -> employee.id().value()))
                .toList();
    }
}
