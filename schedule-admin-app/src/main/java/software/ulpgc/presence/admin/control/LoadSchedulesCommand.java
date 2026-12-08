package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.SchedulesDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.desktop.control.Command;

public class LoadSchedulesCommand implements Command {
    private final AdministrationGateway gateway;
    private final SchedulesDisplay display;

    public LoadSchedulesCommand(AdministrationGateway gateway, SchedulesDisplay display) {
        this.gateway = gateway;
        this.display = display;
    }

    @Override
    public void execute() {
        display.showSchedules(gateway.schedules());
    }
}
