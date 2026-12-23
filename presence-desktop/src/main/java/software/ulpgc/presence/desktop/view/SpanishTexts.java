package software.ulpgc.presence.desktop.view;

import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Interval;
import software.ulpgc.presence.client.model.Justification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Map.entry;

public final class SpanishTexts {
    public static final String NO_EMPLOYEE_SELECTED = "Selecciona primero una persona.";
    public static final String UNAVAILABLE_BACKEND = "No se puede conectar con el backend. Comprueba que está arrancado y pulsa Actualizar.";
    public static final String EVERY_WORK_CENTER = "Todos los centros";
    public static final String EVERY_INCIDENT = "Todas las incidencias";

    private static final Locale SPANISH = Locale.of("es", "ES");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE dd/MM/yyyy", SPANISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final int MINUTES_PER_HOUR = 60;

    private static final Map<DailyStatus, String> STATUSES = new EnumMap<>(Map.of(
            DailyStatus.REST_DAY, "Día de descanso",
            DailyStatus.HOLIDAY, "Festivo",
            DailyStatus.NOT_STARTED, "Jornada sin empezar",
            DailyStatus.PRESENT, "Presente",
            DailyStatus.PENDING_CLOCK_OUT, "Salida pendiente",
            DailyStatus.ABSENT, "Ausente",
            DailyStatus.JUSTIFIED, "Jornada justificada",
            DailyStatus.COMPLIANT, "Jornada conforme",
            DailyStatus.WITH_INCIDENTS, "Con incidencias"));

    private static final Map<IncidentType, String> INCIDENTS = new EnumMap<>(Map.of(
            IncidentType.LATE_ARRIVAL, "Retraso",
            IncidentType.EARLY_DEPARTURE, "Salida temprana",
            IncidentType.ABSENCE, "Ausencia",
            IncidentType.MISSING_CLOCK_OUT, "Salida pendiente de fichar",
            IncidentType.WORK_OUTSIDE_SCHEDULE, "Trabajo fuera de horario"));

    private static final Map<ClockEventType, String> CLOCK_EVENTS = new EnumMap<>(Map.of(
            ClockEventType.CLOCK_IN, "Entrada",
            ClockEventType.CLOCK_OUT, "Salida"));

    private static final Map<ClockEventOrigin, String> ORIGINS = new EnumMap<>(Map.of(
            ClockEventOrigin.ATTENDANCE_APP, "Aplicación de asistencia",
            ClockEventOrigin.MANUAL_CORRECTION, "Corrección manual",
            ClockEventOrigin.HTTP_API, "API HTTP",
            ClockEventOrigin.INITIAL_DATA, "Datos iniciales"));

    private static final Map<String, String> AUDIT_ACTIONS = Map.of(
            "EMPLOYEE_REGISTERED", "Alta de persona",
            "SCHEDULE_DEFINED", "Horario definido",
            "SCHEDULE_ASSIGNED", "Horario asignado",
            "CLOCK_EVENT_REGISTERED", "Fichaje registrado",
            "HOLIDAY_DECLARED", "Festivo declarado",
            "INCIDENTS_JUSTIFIED", "Incidencias justificadas");

    private static final Map<String, String> PROBLEMS_BY_ERROR_CODE = Map.ofEntries(
            entry("DUPLICATE_CLOCK_IN", "Ya hay una entrada abierta: ficha antes la salida."),
            entry("CLOCK_OUT_WITHOUT_CLOCK_IN", "No hay ninguna entrada abierta que cerrar."),
            entry("CLOCK_EVENT_OUT_OF_ORDER", "El fichaje debe ser posterior al último registrado."),
            entry("CLOCK_EVENT_IN_THE_FUTURE", "No se puede registrar un fichaje con una hora futura."),
            entry("SCHEDULE_NOT_ASSIGNED", "Esta persona no tiene ningún horario asignado."),
            entry("DATE_OUTSIDE_ASSIGNMENT_PERIOD", "La fecha queda fuera del periodo de su horario asignado."),
            entry("EMPLOYEE_NOT_FOUND", "La persona seleccionada no existe en el backend."),
            entry("EMPLOYEE_ALREADY_EXISTS", "Ya hay una persona dada de alta con ese código."),
            entry("SCHEDULE_NOT_FOUND", "El horario seleccionado no existe en el backend."),
            entry("SCHEDULE_ALREADY_EXISTS", "Ya hay un horario definido con ese código."),
            entry("OVERLAPPING_ASSIGNMENT", "Esta persona ya tiene un horario asignado durante parte de ese periodo."),
            entry("HOLIDAY_ALREADY_DECLARED", "Ya hay un festivo declarado ese día para ese centro de trabajo."),
            entry("WORK_CENTER_NOT_FOUND", "No trabaja nadie en ese centro de trabajo."),
            entry("OVERLAPPING_JUSTIFICATION", "Esas incidencias ya están justificadas durante parte de ese periodo."),
            entry("NO_WORKING_DAYS", "Marca al menos un día de trabajo."),
            entry("CONTINUOUS_SCHEDULE_NEEDS_ONE_SLOT", "Un horario corrido necesita exactamente un tramo al día."),
            entry("SPLIT_SCHEDULE_NEEDS_TWO_SLOTS", "Un horario partido necesita al menos dos tramos al día."),
            entry("OVERLAPPING_TIME_SLOTS", "Los tramos no pueden solaparse entre sí ni con el primer tramo del día siguiente."),
            entry("ROTATION_WITHOUT_SHIFTS", "El ciclo necesita al menos un día con turno."),
            entry("OVERLAPPING_SHIFTS", "Los turnos de días consecutivos del ciclo no pueden solaparse."),
            entry("ON_CALL_SCHEDULE_WITHOUT_GUARDS", "Un horario de guardias necesita al menos una guardia."),
            entry("OVERLAPPING_GUARDS", "Las guardias no pueden solaparse."),
            entry("INVALID_DATE_RANGE", "La fecha final del periodo no puede ser anterior a la inicial."),
            entry("MISSING_REQUIRED_VALUE", "Faltan datos obligatorios: revisa que todos los campos estén rellenos."),
            entry("INVALID_REQUEST", "La petición enviada al backend no es válida."));

    private SpanishTexts() {
    }

    public static String statusOf(DailyStatus status) {
        return STATUSES.get(status);
    }

    public static String statusOf(DailyAttendance day) {
        return day.holidayName().map(holiday -> statusOnHolidayOf(day.status()) + " (" + holiday + ")").orElse(statusOf(day.status()));
    }

    private static String statusOnHolidayOf(DailyStatus status) {
        return status == DailyStatus.HOLIDAY ? statusOf(status) : statusOf(status) + " en festivo";
    }

    public static String clockTypeOf(ClockEventType type) {
        return CLOCK_EVENTS.get(type);
    }

    public static String originOf(ClockEventOrigin origin) {
        return ORIGINS.get(origin);
    }

    public static String incidentTypeOf(IncidentType type) {
        return INCIDENTS.get(type);
    }

    public static String incidentOf(Incident incident) {
        String label = incidentTypeOf(incident.type());
        String described = incident.deviationMinutes() > 0 ? label + " de " + durationOf(incident.deviationMinutes()) : label;
        return incident.justificationReason().map(reason -> described + " (justificada: " + reason + ")").orElse(described);
    }

    public static String workCenterOf(Holiday holiday) {
        return holiday.localWorkCenter().orElse(EVERY_WORK_CENTER);
    }

    public static String incidentsCoveredBy(Justification justification) {
        return justification.coveredIncidentType().map(SpanishTexts::incidentTypeOf).orElse(EVERY_INCIDENT);
    }

    public static String auditActionOf(String action) {
        return AUDIT_ACTIONS.getOrDefault(action, action);
    }

    public static String employeeOf(Employee employee) {
        return employee.id() + " · " + employee.displayName();
    }

    public static String durationOf(long minutes) {
        long absoluteMinutes = Math.abs(minutes);
        String duration = absoluteMinutes < MINUTES_PER_HOUR
                ? absoluteMinutes + " min"
                : absoluteMinutes / MINUTES_PER_HOUR + " h " + String.format("%02d", absoluteMinutes % MINUTES_PER_HOUR) + " min";
        return minutes < 0 ? "-" + duration : duration;
    }

    public static String signedDurationOf(long minutes) {
        return minutes > 0 ? "+" + durationOf(minutes) : durationOf(minutes);
    }

    public static String dateOf(LocalDate date) {
        return DATE.format(date);
    }

    public static String dayOf(LocalDate date) {
        return DAY.format(date);
    }

    public static String timeOf(LocalDateTime dateTime) {
        return TIME.format(dateTime);
    }

    public static String timeOf(LocalTime time) {
        return TIME.format(time);
    }

    public static String dateTimeOf(LocalDateTime dateTime) {
        return DATE_TIME.format(dateTime);
    }

    public static String intervalsOf(List<Interval> intervals) {
        return intervals.stream()
                .map(interval -> timeOf(interval.start()) + " a " + timeOf(interval.end()))
                .collect(Collectors.joining(" y "));
    }

    public static String registeredClockEventOf(ClockEvent event) {
        return clockTypeOf(event.type()) + " registrada el " + dateOf(event.occurredAt().toLocalDate()) + " a las " + timeOf(event.occurredAt());
    }

    public static String problemOf(BackendRejectedRequestException rejection) {
        return PROBLEMS_BY_ERROR_CODE.getOrDefault(rejection.errorCode(), "El backend rechazó la operación: " + rejection.getMessage());
    }
}
