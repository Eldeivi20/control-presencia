package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.query.view.DateRange;
import software.ulpgc.presence.query.view.PeriodSelection;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

class PeriodFields extends JPanel implements PeriodSelection {
    private final DateField from;
    private final DateField to;

    PeriodFields(DateRange initialPeriod) {
        super(new FlowLayout(FlowLayout.LEADING, 8, 0));
        this.from = new DateField(initialPeriod.from());
        this.to = new DateField(initialPeriod.to());
        add(new JLabel("Desde:"));
        add(from);
        add(new JLabel("Hasta:"));
        add(to);
    }

    @Override
    public DateRange selectedPeriod() {
        return new DateRange(from.selectedDay(), to.selectedDay());
    }
}
