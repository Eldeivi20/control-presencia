package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.HolidaysDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.desktop.control.Command;

public class LoadHolidaysCommand implements Command {
    private final AdministrationGateway gateway;
    private final HolidaysDisplay display;

    public LoadHolidaysCommand(AdministrationGateway gateway, HolidaysDisplay display) {
        this.gateway = gateway;
        this.display = display;
    }

    @Override
    public void execute() {
        display.showHolidays(gateway.holidays());
    }
}
