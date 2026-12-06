package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.query.view.DailyOverviewDisplay;
import software.ulpgc.presence.query.view.DaySelection;

public class ShowDailyOverviewCommand implements Command {
    private final QueryGateway gateway;
    private final DaySelection selection;
    private final DailyOverviewDisplay display;

    public ShowDailyOverviewCommand(QueryGateway gateway, DaySelection selection, DailyOverviewDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
    }

    @Override
    public void execute() {
        display.showDailyOverview(gateway.dailyOverviewOn(selection.selectedDay()));
    }
}
