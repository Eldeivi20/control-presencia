package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.desktop.swing.PeriodFields;
import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.PeriodSelection;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.query.view.AuditTrailTable;

import java.time.LocalDate;

class AuditTrailTab extends QueryTab implements PeriodSelection {
    private final PeriodFields period = new PeriodFields(DateRange.twoWeeksEndingOn(LocalDate.now()));
    private final ResultTableView auditTrail = new ResultTableView(AuditTrailTable.COLUMNS);

    AuditTrailTab() {
        addFilters(period);
        addResults(auditTrail);
    }

    @Override
    public DateRange selectedPeriod() {
        return period.selectedPeriod();
    }

    void display(ResultTable auditEntries) {
        auditTrail.display(auditEntries);
    }
}
