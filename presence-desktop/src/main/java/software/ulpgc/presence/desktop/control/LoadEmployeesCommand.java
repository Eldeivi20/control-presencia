package software.ulpgc.presence.desktop.control;

import software.ulpgc.presence.client.PresenceGateway;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;

public class LoadEmployeesCommand implements Command {
    private final PresenceGateway gateway;
    private final EmployeesDisplay display;

    public LoadEmployeesCommand(PresenceGateway gateway, EmployeesDisplay display) {
        this.gateway = gateway;
        this.display = display;
    }

    @Override
    public void execute() {
        display.showEmployees(gateway.employees());
    }
}
