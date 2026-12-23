package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.ScheduleType;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.employeeOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.incidentsCoveredBy;

public final class AdministrationTexts {
    public static final String NO_SCHEDULE_SELECTED = "Selecciona primero un horario.";

    private static final Locale SPANISH = Locale.of("es", "ES");

    private static final Map<ScheduleType, String> SCHEDULE_TYPES = new EnumMap<>(Map.of(
            ScheduleType.CONTINUOUS, "Horario corrido",
            ScheduleType.SPLIT, "Horario partido",
            ScheduleType.ROTATING_SHIFTS, "Turnos rotatorios",
            ScheduleType.ON_CALL, "Guardias"));

    private AdministrationTexts() {
    }

    public static String scheduleTypeOf(ScheduleType type) {
        return SCHEDULE_TYPES.get(type);
    }

    public static String scheduleOf(Schedule schedule) {
        return schedule.id() + " · " + schedule.name();
    }

    public static String weekdayOf(DayOfWeek day) {
        return day.getDisplayName(TextStyle.FULL, SPANISH);
    }

    public static String capitalized(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(SPANISH) + text.substring(1);
    }

    public static String registeredEmployeeOf(Employee employee) {
        return "Se ha dado de alta a " + employeeOf(employee) + ".";
    }

    public static String definedScheduleOf(Schedule schedule) {
        return "Se ha definido el horario «" + schedule.name() + "» con el código " + schedule.id() + ".";
    }

    public static String declaredHolidayOf(Holiday holiday) {
        return "Se ha declarado festivo el " + dateOf(holiday.date()) + " (" + holiday.name() + ") para "
                + holiday.localWorkCenter().map(workCenter -> "el centro " + workCenter).orElse("todos los centros") + ".";
    }

    public static String justifiedIncidentsOf(Justification justification) {
        return "Se ha registrado la justificación de " + justification.employeeId() + " del " + dateOf(justification.from())
                + " al " + dateOf(justification.to()) + " (" + incidentsCoveredBy(justification) + ").";
    }

    public static String assignedScheduleOf(Assignment assignment) {
        return "Se ha asignado el horario " + assignment.scheduleId() + " a " + assignment.employeeId()
                + " del " + dateOf(assignment.from()) + " al " + dateOf(assignment.to()) + ".";
    }
}
