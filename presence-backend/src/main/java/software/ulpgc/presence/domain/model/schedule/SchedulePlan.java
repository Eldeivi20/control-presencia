package software.ulpgc.presence.domain.model.schedule;

import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.exceptions.OverlappingAssignmentException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.domain.model.calendar.HolidayCalendar;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record SchedulePlan(EmployeeId employeeId, List<ScheduleAssignment> assignments, Map<ScheduleId, Schedule> schedules) implements ExpectedWorkdays {
    public SchedulePlan {
        employeeId = requirePresent(employeeId, "schedule plan employee id");
        assignments = inOrderOfStart(requirePresent(assignments, "schedule assignments"));
        schedules = Map.copyOf(requirePresent(schedules, "assigned schedules"));
        requireScheduleOfEveryAssignment(assignments, schedules);
        requireNoOverlappingAssignments(employeeId, assignments);
    }

    public static SchedulePlan empty(EmployeeId employeeId) {
        return new SchedulePlan(employeeId, List.of(), Map.of());
    }

    public SchedulePlan assign(ScheduleAssignment assignment, Schedule schedule) {
        requirePresent(assignment, "new schedule assignment");
        requirePresent(schedule, "assigned schedule");
        Map<ScheduleId, Schedule> extendedSchedules = new HashMap<>(schedules);
        extendedSchedules.put(schedule.id(), schedule);
        return new SchedulePlan(employeeId, Stream.concat(assignments.stream(), Stream.of(assignment)).toList(), extendedSchedules);
    }

    public Optional<Schedule> scheduleOn(LocalDate date) {
        return assignments.stream()
                .filter(assignment -> assignment.isActiveOn(date))
                .findFirst()
                .map(assignment -> schedules.get(assignment.scheduleId()));
    }

    public boolean covers(LocalDate date) {
        return scheduleOn(date).isPresent();
    }

    @Override
    public ExpectedWorkday on(LocalDate date) {
        return scheduleOn(date)
                .map(schedule -> schedule.expectedWorkdayOn(date))
                .orElseGet(() -> ExpectedWorkday.restDay(date));
    }

    public ExpectedWorkdays observing(HolidayCalendar holidays, String workCenter) {
        requirePresent(holidays, "holiday calendar");
        String employeeWorkCenter = requireText(workCenter, "work center of the schedule plan");
        return date -> scheduleOn(date)
                .filter(Schedule::restsOnHolidays)
                .flatMap(schedule -> holidays.holidayOn(date, employeeWorkCenter))
                .map(ExpectedWorkday::holiday)
                .orElseGet(() -> on(date));
    }

    public void requireCoverageOf(DateRange period) {
        if (assignments.isEmpty()) throw new ScheduleNotAssignedException(employeeId);
        Optional<LocalDate> firstUncoveredDay = period.days().filter(day -> !covers(day)).findFirst();
        if (firstUncoveredDay.isPresent()) throw new DateOutsideAssignmentPeriodException(employeeId, firstUncoveredDay.get());
    }

    private static List<ScheduleAssignment> inOrderOfStart(List<ScheduleAssignment> assignments) {
        return assignments.stream()
                .sorted(Comparator.comparing(assignment -> assignment.period().start()))
                .toList();
    }

    private static void requireScheduleOfEveryAssignment(List<ScheduleAssignment> assignments, Map<ScheduleId, Schedule> schedules) {
        Optional<ScheduleId> scheduleWithoutDefinition = assignments.stream()
                .map(ScheduleAssignment::scheduleId)
                .filter(scheduleId -> !schedules.containsKey(scheduleId))
                .findFirst();
        if (scheduleWithoutDefinition.isPresent())
            throw new MissingRequiredValueException("definition of schedule " + scheduleWithoutDefinition.get());
    }

    private static void requireNoOverlappingAssignments(EmployeeId employeeId, List<ScheduleAssignment> assignments) {
        Optional<ScheduleAssignment> overlappingAssignment = IntStream.range(1, assignments.size())
                .filter(index -> assignments.get(index - 1).overlaps(assignments.get(index)))
                .mapToObj(assignments::get)
                .findFirst();
        if (overlappingAssignment.isPresent())
            throw new OverlappingAssignmentException(employeeId, overlappingAssignment.get().period());
    }
}
