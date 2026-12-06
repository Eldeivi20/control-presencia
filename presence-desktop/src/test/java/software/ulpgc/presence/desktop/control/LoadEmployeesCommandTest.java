package software.ulpgc.presence.desktop.control;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.PresenceGateway;
import software.ulpgc.presence.client.model.Employee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoadEmployeesCommandTest {
    private static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");

    @Test
    void loadedEmployeesAreShownOnTheScreen() {
        RecordingScreen screen = new RecordingScreen();
        new LoadEmployeesCommand(backendWith(OFFICE_WORKER), screen).execute();
        assertEquals(List.of(OFFICE_WORKER), screen.employees);
    }

    private static PresenceGateway backendWith(Employee... employees) {
        return new PresenceGateway() {
            @Override
            public boolean isBackendAvailable() {
                return true;
            }

            @Override
            public List<Employee> employees() {
                return List.of(employees);
            }
        };
    }
}
