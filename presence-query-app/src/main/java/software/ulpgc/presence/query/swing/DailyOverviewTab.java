package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.desktop.swing.DateField;
import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.query.view.DailyOverviewTable;
import software.ulpgc.presence.query.view.DaySelection;

import javax.swing.JLabel;
import java.time.LocalDate;

class DailyOverviewTab extends QueryTab implements DaySelection {
    private final DateField day = new DateField(LocalDate.now());
    private final ResultTableView overview = new ResultTableView(DailyOverviewTable.COLUMNS);

    DailyOverviewTab() {
        addFilters(new JLabel("Día:"), day);
        addResults(overview);
    }

    @Override
    public LocalDate selectedDay() {
        return day.selectedDay();
    }

    void display(ResultTable dailyOverview) {
        overview.display(dailyOverview);
    }
}
