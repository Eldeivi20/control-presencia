package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.query.view.IncidentTypeSelection;
import software.ulpgc.presence.query.view.IncidentsDisplay;

public class ShowIncidentsCommand implements Command {
    private final QueryGateway gateway;
    private final PeriodSelection periodSelection;
    private final IncidentTypeSelection typeSelection;
    private final IncidentsDisplay display;

    public ShowIncidentsCommand(QueryGateway gateway, PeriodSelection periodSelection, IncidentTypeSelection typeSelection, IncidentsDisplay display) {
        this.gateway = gateway;
        this.periodSelection = periodSelection;
        this.typeSelection = typeSelection;
        this.display = display;
    }

    @Override
    public void execute() {
        DateRange period = periodSelection.selectedPeriod();
        display.showIncidents(gateway.incidentsIn(period.from(), period.to(), typeSelection.selectedIncidentType()), gateway.employees());
    }
}
