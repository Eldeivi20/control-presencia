package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

public record EmployeeJson(String id, String displayName, String workCenter) {
    public static EmployeeJson from(Employee employee) {
        return new EmployeeJson(employee.id().value(), employee.displayName(), employee.workCenter());
    }

    public Employee toEmployee() {
        return new Employee(new EmployeeId(id), displayName, workCenter);
    }
}
