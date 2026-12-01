package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.exceptions.EmployeeNotFoundException;
import software.ulpgc.presence.application.exceptions.ScheduleNotFoundException;
import software.ulpgc.presence.application.port.out.AssignmentRepository;
import software.ulpgc.presence.application.port.out.ClockEventStore;
import software.ulpgc.presence.application.port.out.EmployeeRepository;
import software.ulpgc.presence.application.port.out.ScheduleRepository;
import software.ulpgc.presence.domain.model.attendance.AttendanceTimeline;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SchedulePlan;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class PersonnelFiles {
    private final EmployeeRepository employees;
    private final ScheduleRepository schedules;
    private final AssignmentRepository assignments;
    private final ClockEventStore clockEvents;

    public PersonnelFiles(EmployeeRepository employees, ScheduleRepository schedules, AssignmentRepository assignments, ClockEventStore clockEvents) {
        this.employees = requirePresent(employees, "employee repository");
        this.schedules = requirePresent(schedules, "schedule repository");
        this.assignments = requirePresent(assignments, "assignment repository");
        this.clockEvents = requirePresent(clockEvents, "clock event store");
    }

    public PersonnelFile of(EmployeeId employeeId) {
        return fileOf(employee(employeeId));
    }

    public List<PersonnelFile> all() {
        return employees.findAll().stream()
                .map(this::fileOf)
                .toList();
    }

    public Employee employee(EmployeeId employeeId) {
        return employees.findById(employeeId).orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public void requireEmployee(EmployeeId employeeId) {
        employee(employeeId);
    }

    public Schedule schedule(ScheduleId scheduleId) {
        return schedules.findById(scheduleId).orElseThrow(() -> new ScheduleNotFoundException(scheduleId));
    }

    public SchedulePlan planOf(EmployeeId employeeId) {
        List<ScheduleAssignment> employeeAssignments = assignments.findByEmployee(employeeId);
        Map<ScheduleId, Schedule> assignedSchedules = employeeAssignments.stream()
                .map(ScheduleAssignment::scheduleId)
                .distinct()
                .collect(Collectors.toMap(Function.identity(), this::schedule));
        return new SchedulePlan(employeeId, employeeAssignments, assignedSchedules);
    }

    public AttendanceTimeline timelineOf(EmployeeId employeeId) {
        return new AttendanceTimeline(employeeId, clockEvents.eventsOf(employeeId));
    }

    private PersonnelFile fileOf(Employee employee) {
        return new PersonnelFile(employee, timelineOf(employee.id()), planOf(employee.id()));
    }
}
