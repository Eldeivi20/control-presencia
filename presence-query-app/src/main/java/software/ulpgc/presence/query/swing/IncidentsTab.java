package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.swing.PeriodFields;
import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.query.view.IncidentTypeSelection;
import software.ulpgc.presence.query.view.IncidentsTable;

import javax.swing.JLabel;
import java.time.LocalDate;
import java.util.Optional;

class IncidentsTab extends QueryTab implements PeriodSelection, IncidentTypeSelection {
    private final PeriodFields period = new PeriodFields(DateRange.twoWeeksEndingOn(LocalDate.now()));
    private final IncidentTypeSelector type = new IncidentTypeSelector();
    private final ResultTableView incidents = new ResultTableView(IncidentsTable.COLUMNS);

    IncidentsTab() {
        addFilters(period, new JLabel("Tipo:"), type);
        addResults(incidents);
    }

    @Override
    public DateRange selectedPeriod() {
        return period.selectedPeriod();
    }

    @Override
    public Optional<IncidentType> selectedIncidentType() {
        return type.selectedIncidentType();
    }

    void display(ResultTable detectedIncidents) {
        incidents.display(detectedIncidents);
    }
}
