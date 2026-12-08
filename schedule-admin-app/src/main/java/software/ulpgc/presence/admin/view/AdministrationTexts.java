package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Schedule;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.employeeOf;

public final class AdministrationTexts {
    public static final String NO_SCHEDULE_SELECTED = "Selecciona primero un horario.";

    private AdministrationTexts() {
    }

    public static String registeredEmployeeOf(Employee employee) {
        return "Se ha dado de alta a " + employeeOf(employee) + ".";
    }

    public static String definedScheduleOf(Schedule schedule) {
        return "Se ha definido el horario «" + schedule.name() + "» con el código " + schedule.id() + ".";
    }

    public static String assignedScheduleOf(Assignment assignment) {
        return "Se ha asignado el horario " + assignment.scheduleId() + " a " + assignment.employeeId()
                + " del " + dateOf(assignment.from()) + " al " + dateOf(assignment.to()) + ".";
    }
}
