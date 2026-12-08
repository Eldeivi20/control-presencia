package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.desktop.view.DateRange;
import software.ulpgc.presence.desktop.view.PeriodSelection;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

public class PeriodFields extends JPanel implements PeriodSelection {
    private final DateField from;
    private final DateField to;

    public PeriodFields(DateRange initialPeriod) {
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
