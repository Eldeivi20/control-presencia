package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.query.view.AuditTrailTable;
import software.ulpgc.presence.query.view.DateRange;
import software.ulpgc.presence.query.view.PeriodSelection;
import software.ulpgc.presence.query.view.ResultTable;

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
