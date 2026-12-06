package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Incident;

import java.util.List;

public interface IncidentsDisplay {
    void showIncidents(List<Incident> incidents, List<Employee> employees);
}
