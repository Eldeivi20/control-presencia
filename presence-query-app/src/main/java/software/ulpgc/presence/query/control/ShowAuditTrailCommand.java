package software.ulpgc.presence.query.control;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.query.view.AuditTrailDisplay;
import software.ulpgc.presence.query.view.DateRange;
import software.ulpgc.presence.query.view.PeriodSelection;

public class ShowAuditTrailCommand implements Command {
    private final QueryGateway gateway;
    private final PeriodSelection selection;
    private final AuditTrailDisplay display;

    public ShowAuditTrailCommand(QueryGateway gateway, PeriodSelection selection, AuditTrailDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
    }

    @Override
    public void execute() {
        DateRange period = selection.selectedPeriod();
        display.showAuditEntries(gateway.auditEntriesIn(period.from(), period.to()));
    }
}
