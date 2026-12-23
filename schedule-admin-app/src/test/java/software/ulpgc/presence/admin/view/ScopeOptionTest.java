package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.IncidentType;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScopeOptionTest {
    @Test
    void everyWorkCenterComesFirstAndThenEachWorkCenterOfTheEmployeesOnceInOrder() {
        List<ScopeOption<String>> options = ScopeOption.workCentersOf(List.of(
                new Employee("EMP-002", "Camarero de prueba", "Restaurante"),
                new Employee("EMP-001", "Oficinista de prueba", "Oficina central"),
                new Employee("EMP-005", "Persona sin horario asignado", "Oficina central")));
        assertEquals(List.of(
                new ScopeOption<>(Optional.empty(), "Todos los centros"),
                new ScopeOption<>(Optional.of("Oficina central"), "Oficina central"),
                new ScopeOption<>(Optional.of("Restaurante"), "Restaurante")), options);
    }

    @Test
    void everyIncidentComesFirstAndThenEachIncidentType() {
        List<ScopeOption<IncidentType>> options = ScopeOption.incidentTypes();
        assertEquals(IncidentType.values().length + 1, options.size());
        assertEquals(new ScopeOption<IncidentType>(Optional.empty(), "Todas las incidencias"), options.getFirst());
        assertEquals(new ScopeOption<>(Optional.of(IncidentType.LATE_ARRIVAL), "Retraso"), options.get(1));
    }
}
