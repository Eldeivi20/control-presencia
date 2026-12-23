package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dayOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.durationOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.incidentTypeOf;

public final class IncidentsTable {
    public static final List<String> COLUMNS = List.of("Día", "Persona", "Incidencia", "Desviación", "Justificación");

    private IncidentsTable() {
    }

    public static ResultTable of(List<Incident> incidents, List<Employee> employees) {
        Map<String, Employee> employeesById = employees.stream().collect(Collectors.toMap(Employee::id, Function.identity()));
        return new ResultTable(COLUMNS, incidents.stream().map(incident -> rowOf(incident, employeesById)).toList());
    }

    private static ResultRow rowOf(Incident incident, Map<String, Employee> employeesById) {
        return new ResultRow(List.of(
                dayOf(incident.date()),
                Optional.ofNullable(employeesById.get(incident.employeeId())).map(SpanishTexts::employeeOf).orElse(incident.employeeId()),
                incidentTypeOf(incident.type()),
                incident.deviationMinutes() > 0 ? durationOf(incident.deviationMinutes()) : ResultTable.NO_VALUE,
                incident.justificationReason().orElse(ResultTable.NO_VALUE)),
                Tone.of(incident));
    }
}
