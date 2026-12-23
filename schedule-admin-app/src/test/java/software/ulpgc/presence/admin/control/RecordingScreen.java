package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AssignmentForm;
import software.ulpgc.presence.admin.view.AssignmentsDisplay;
import software.ulpgc.presence.admin.view.EmployeeForm;
import software.ulpgc.presence.admin.view.HolidayForm;
import software.ulpgc.presence.admin.view.HolidaysDisplay;
import software.ulpgc.presence.admin.view.JustificationForm;
import software.ulpgc.presence.admin.view.JustificationsDisplay;
import software.ulpgc.presence.admin.view.ScheduleDraft;
import software.ulpgc.presence.admin.view.ScheduleForm;
import software.ulpgc.presence.admin.view.SchedulesDisplay;
import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.ScheduleType;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.FeedbackDisplay;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class RecordingScreen implements EmployeeForm, ScheduleForm, AssignmentForm, HolidayForm, JustificationForm, FeedbackDisplay, SuccessDisplay,
        EmployeesDisplay, SchedulesDisplay, AssignmentsDisplay, HolidaysDisplay, JustificationsDisplay {
    Employee employeeToRegister = new Employee("EMP-006", "Dependienta de prueba", "Tienda");
    ScheduleDraft scheduleDraft = new ScheduleDraft(ScheduleType.SPLIT, "shop-split", "Tienda", List.of(DayOfWeek.SATURDAY),
            "10:00-14:00, 17:00-21:00", LocalDate.of(2026, 11, 2), "", "");
    Optional<String> selectedEmployee = Optional.of("EMP-001");
    Optional<String> selectedSchedule = Optional.of("office-continuous");
    DateRange selectedPeriod = new DateRange(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 12, 31));
    Holiday holidayToDeclare = Holiday.forWorkCenter(LocalDate.of(2026, 12, 7), "Fiesta local", "Oficina central");
    Optional<IncidentType> selectedIncidentType = Optional.empty();
    String reason = "Huelga";
    final List<Object> shown = new ArrayList<>();
    final List<String> successes = new ArrayList<>();
    final List<String> problems = new ArrayList<>();

    @Override
    public Employee employeeToRegister() {
        return employeeToRegister;
    }

    @Override
    public ScheduleDraft scheduleDraft() {
        return scheduleDraft;
    }

    @Override
    public Optional<String> selectedEmployeeId() {
        return selectedEmployee;
    }

    @Override
    public Optional<String> selectedScheduleId() {
        return selectedSchedule;
    }

    @Override
    public DateRange selectedPeriod() {
        return selectedPeriod;
    }

    @Override
    public Holiday holidayToDeclare() {
        return holidayToDeclare;
    }

    @Override
    public Optional<IncidentType> selectedIncidentType() {
        return selectedIncidentType;
    }

    @Override
    public String reason() {
        return reason;
    }

    @Override
    public void showBackendAvailability(boolean available) {
    }

    @Override
    public void showProblem(String message) {
        problems.add(message);
    }

    @Override
    public void showSuccess(String message) {
        successes.add(message);
    }

    @Override
    public void showEmployees(List<Employee> employees) {
        shown.add(employees);
    }

    @Override
    public void showSchedules(List<Schedule> schedules) {
        shown.add(schedules);
    }

    @Override
    public void showAssignments(List<Assignment> assignments, List<Schedule> schedules) {
        shown.add(assignments);
        shown.add(schedules);
    }

    @Override
    public void showHolidays(List<Holiday> holidays) {
        shown.add(holidays);
    }

    @Override
    public void showJustifications(List<Justification> justifications) {
        shown.add(justifications);
    }
}
