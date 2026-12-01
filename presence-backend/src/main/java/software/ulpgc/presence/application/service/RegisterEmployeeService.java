package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.exceptions.EmployeeAlreadyExistsException;
import software.ulpgc.presence.application.port.in.RegisterEmployeeUseCase;
import software.ulpgc.presence.application.port.out.EmployeeRepository;
import software.ulpgc.presence.domain.model.employee.Employee;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class RegisterEmployeeService implements RegisterEmployeeUseCase {
    private final EmployeeRepository employees;

    public RegisterEmployeeService(EmployeeRepository employees) {
        this.employees = requirePresent(employees, "employee repository");
    }

    @Override
    public Employee register(Employee employee) {
        requirePresent(employee, "employee to register");
        if (employees.findById(employee.id()).isPresent()) throw new EmployeeAlreadyExistsException(employee.id());
        employees.save(employee);
        return employee;
    }
}
