package software.ulpgc.presence.query.swing;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.stream.Stream;

abstract class QueryTab extends JPanel {
    private final JButton queryButton = new JButton("Consultar");

    QueryTab() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    void onQuery(Runnable query) {
        queryButton.addActionListener(event -> query.run());
    }

    void addFilters(JComponent... filters) {
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        Stream.of(filters).forEach(filterBar::add);
        filterBar.add(queryButton);
        add(filterBar, BorderLayout.NORTH);
    }

    void addResults(JComponent results) {
        add(results, BorderLayout.CENTER);
    }
}
