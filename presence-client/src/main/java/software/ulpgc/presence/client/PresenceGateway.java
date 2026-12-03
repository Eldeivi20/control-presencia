package software.ulpgc.presence.client;

import software.ulpgc.presence.client.model.Employee;

import java.util.List;

public interface PresenceGateway {
    boolean isBackendAvailable();

    List<Employee> employees();
}
