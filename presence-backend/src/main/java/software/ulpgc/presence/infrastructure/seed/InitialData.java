package software.ulpgc.presence.infrastructure.seed;

import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.domain.model.attendance.Justification;
import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.domain.model.calendar.HolidayCalendar;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkdays;
import software.ulpgc.presence.domain.model.schedule.Guard;
import software.ulpgc.presence.domain.model.schedule.OnCallSchedule;
import software.ulpgc.presence.domain.model.schedule.RestDay;
import software.ulpgc.presence.domain.model.schedule.RotatingShiftSchedule;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SchedulePlan;
import software.ulpgc.presence.domain.model.schedule.Shift;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.MonthDay;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

public record InitialData(List<Employee> employees,
                          List<Schedule> schedules,
                          List<ScheduleAssignment> assignments,
                          List<Holiday> holidays,
                          List<Justification> justifications) {
    public static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");
    public static final EmployeeId WAITER = new EmployeeId("EMP-002");
    public static final EmployeeId NURSE = new EmployeeId("EMP-003");
    public static final EmployeeId DOCTOR = new EmployeeId("EMP-004");
    public static final EmployeeId NEWCOMER = new EmployeeId("EMP-005");

    private static final int DAYS_ASSIGNED_BEFORE_TODAY = 28;
    private static final int DAYS_ASSIGNED_AFTER_TODAY = 180;
    private static final TimeSlot FULL_DAY_GUARD = TimeSlot.startingAt(LocalTime.of(8, 0), Duration.ofHours(24));
    private static final TimeSlot AFTERNOON_AND_NIGHT_GUARD = slot(15, 8);
    private static final Map<DayOfWeek, TimeSlot> GUARD_BY_WEEKDAY = Map.of(SATURDAY, FULL_DAY_GUARD, WEDNESDAY, AFTERNOON_AND_NIGHT_GUARD);
    private static final String HEAD_OFFICE = "Oficina central";
    private static final Map<MonthDay, String> HOLIDAYS_OF_EVERY_WORK_CENTER = Map.of(
            MonthDay.of(1, 1), "Año Nuevo",
            MonthDay.of(1, 6), "Epifanía del Señor",
            MonthDay.of(5, 1), "Fiesta del Trabajo",
            MonthDay.of(5, 30), "Día de Canarias",
            MonthDay.of(8, 15), "Asunción de la Virgen",
            MonthDay.of(10, 12), "Fiesta Nacional de España",
            MonthDay.of(11, 1), "Todos los Santos",
            MonthDay.of(12, 6), "Día de la Constitución Española",
            MonthDay.of(12, 8), "Inmaculada Concepción",
            MonthDay.of(12, 25), "Natividad del Señor");
    private static final MonthDay LOCAL_HOLIDAY_OF_THE_HEAD_OFFICE = MonthDay.of(6, 24);

    public InitialData {
        employees = List.copyOf(employees);
        schedules = List.copyOf(schedules);
        assignments = List.copyOf(assignments);
        holidays = List.copyOf(holidays);
        justifications = List.copyOf(justifications);
    }

    public static InitialData relativeTo(LocalDate today) {
        DateRange assignedPeriod = new DateRange(today.minusDays(DAYS_ASSIGNED_BEFORE_TODAY), today.plusDays(DAYS_ASSIGNED_AFTER_TODAY));
        Schedule office = office();
        Schedule restaurant = restaurant();
        Schedule hospitalWard = hospitalWard(assignedPeriod.start().with(TemporalAdjusters.previousOrSame(MONDAY)));
        Schedule emergencyGuards = emergencyGuards(assignedPeriod);
        return new InitialData(
                List.of(
                        new Employee(OFFICE_WORKER, "Oficinista de prueba", HEAD_OFFICE),
                        new Employee(WAITER, "Camarero de prueba", "Restaurante"),
                        new Employee(NURSE, "Enfermera de prueba", "Hospital: planta"),
                        new Employee(DOCTOR, "Médico de guardia de prueba", "Hospital: urgencias"),
                        new Employee(NEWCOMER, "Persona sin horario asignado", HEAD_OFFICE)),
                List.of(office, restaurant, hospitalWard, emergencyGuards),
                List.of(
                        new ScheduleAssignment(OFFICE_WORKER, office.id(), assignedPeriod),
                        new ScheduleAssignment(WAITER, restaurant.id(), assignedPeriod),
                        new ScheduleAssignment(NURSE, hospitalWard.id(), assignedPeriod),
                        new ScheduleAssignment(DOCTOR, emergencyGuards.id(), assignedPeriod)),
                Stream.concat(holidaysOf(today.getYear()), holidaysOf(today.getYear() + 1)).toList(),
                List.of(
                        Justification.ofIncidentType(OFFICE_WORKER, DateRange.singleDay(DemoBehaviour.ABSENCE.dateBefore(today)),
                                IncidentType.ABSENCE, "Cita médica"),
                        Justification.ofIncidentType(WAITER, DateRange.singleDay(DemoBehaviour.LATE_ARRIVAL.dateBefore(today)),
                                IncidentType.LATE_ARRIVAL, "Retraso del transporte público")));
    }

    public Schedule scheduleOf(ScheduleAssignment assignment) {
        return schedules.stream()
                .filter(schedule -> schedule.id().equals(assignment.scheduleId()))
                .findFirst()
                .orElseThrow();
    }

    public ExpectedWorkdays expectedWorkdaysOf(ScheduleAssignment assignment) {
        return SchedulePlan.empty(assignment.employeeId())
                .assign(assignment, scheduleOf(assignment))
                .observing(new HolidayCalendar(holidays), workCenterOf(assignment.employeeId()));
    }

    private String workCenterOf(EmployeeId employeeId) {
        return employees.stream()
                .filter(employee -> employee.id().equals(employeeId))
                .findFirst()
                .orElseThrow()
                .workCenter();
    }

    private static Stream<Holiday> holidaysOf(int year) {
        Stream<Holiday> holidaysOfEveryWorkCenter = HOLIDAYS_OF_EVERY_WORK_CENTER.entrySet().stream()
                .map(holiday -> Holiday.forEveryWorkCenter(holiday.getKey().atYear(year), holiday.getValue()));
        Holiday localHoliday = Holiday.forWorkCenter(LOCAL_HOLIDAY_OF_THE_HEAD_OFFICE.atYear(year), "Fiesta local", HEAD_OFFICE);
        return Stream.concat(holidaysOfEveryWorkCenter, Stream.of(localHoliday))
                .sorted(Comparator.comparing(Holiday::date));
    }

    private static Schedule office() {
        return ContinuousSchedule.of(
                new ScheduleId("office-continuous"),
                "Oficina: lunes a viernes de 08:00 a 15:00",
                WorkingDays.mondayToFriday(),
                slot(8, 15));
    }

    private static Schedule restaurant() {
        return SplitSchedule.of(
                new ScheduleId("restaurant-split"),
                "Restaurante: martes a domingo de 12:00 a 16:00 y de 20:00 a 24:00",
                WorkingDays.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY),
                List.of(slot(12, 16), slot(20, 0)));
    }

    private static Schedule hospitalWard(LocalDate cycleStart) {
        Shift morning = new Shift("Mañana", slot(7, 15));
        Shift afternoon = new Shift("Tarde", slot(15, 23));
        Shift night = new Shift("Noche", slot(23, 7));
        RestDay rest = new RestDay();
        return new RotatingShiftSchedule(
                new ScheduleId("hospital-rotating-shifts"),
                "Planta de hospital: dos mañanas, dos tardes, dos noches y dos descansos",
                cycleStart,
                List.of(morning, morning, afternoon, afternoon, night, night, rest, rest));
    }

    private static Schedule emergencyGuards(DateRange period) {
        List<Guard> guards = period.days()
                .filter(day -> GUARD_BY_WEEKDAY.containsKey(day.getDayOfWeek()))
                .map(day -> new Guard(day, GUARD_BY_WEEKDAY.get(day.getDayOfWeek())))
                .toList();
        return new OnCallSchedule(
                new ScheduleId("emergency-guards"),
                "Urgencias: guardias de 24 horas los sábados y de 17 horas los miércoles",
                guards);
    }

    private static TimeSlot slot(int startHour, int endHour) {
        return TimeSlot.between(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }
}
