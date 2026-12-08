package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.Slot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

class FakeAdministrationGateway implements AdministrationGateway {
    static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");
    static final Schedule OFFICE = Schedule.continuous("office-continuous", "Oficina",
            List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
            new Slot(LocalTime.of(8, 0), LocalTime.of(15, 0)));
    static final Assignment OFFICE_ASSIGNMENT = new Assignment("EMP-001", "office-continuous", LocalDate.of(2026, 11, 1), LocalDate.of(2027, 5, 31));

    final List<String> requests = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>(List.of(OFFICE_WORKER));
    private final List<Schedule> schedules = new ArrayList<>(List.of(OFFICE));
    private final List<Assignment> assignments = new ArrayList<>(List.of(OFFICE_ASSIGNMENT));

    @Override
    public boolean isBackendAvailable() {
        return true;
    }

    @Override
    public List<Employee> employees() {
        requests.add("employees");
        return List.copyOf(employees);
    }

    @Override
    public Employee registerEmployee(Employee employee) {
        requests.add("register " + employee.id());
        employees.add(employee);
        return employee;
    }

    @Override
    public List<Schedule> schedules() {
        requests.add("schedules");
        return List.copyOf(schedules);
    }

    @Override
    public Schedule defineSchedule(Schedule schedule) {
        requests.add("define " + schedule.id());
        schedules.add(schedule);
        return schedule;
    }

    @Override
    public List<Assignment> assignmentsOf(String employeeId) {
        requests.add("assignments of " + employeeId);
        return assignments.stream().filter(assignment -> assignment.employeeId().equals(employeeId)).toList();
    }

    @Override
    public Assignment assignSchedule(String employeeId, String scheduleId, LocalDate from, LocalDate to) {
        requests.add("assign " + scheduleId + " to " + employeeId + " from " + from + " to " + to);
        Assignment assignment = new Assignment(employeeId, scheduleId, from, to);
        assignments.add(assignment);
        return assignment;
    }
}
