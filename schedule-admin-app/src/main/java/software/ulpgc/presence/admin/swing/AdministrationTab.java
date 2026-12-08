package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.desktop.swing.ResultTableView;
import software.ulpgc.presence.desktop.view.ResultTable;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.stream.Stream;

abstract class AdministrationTab extends JPanel {
    private final JButton actionButton;
    private final ResultTableView results;

    AdministrationTab(String actionName, String resultsHeading, List<String> columns) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        this.actionButton = new JButton(actionName);
        this.results = new ResultTableView(columns);
        add(headed(resultsHeading, results), BorderLayout.CENTER);
    }

    void onAction(Runnable action) {
        actionButton.addActionListener(event -> action.run());
    }

    void display(ResultTable table) {
        results.display(table);
    }

    void addForm(String title, JComponent... sections) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.PAGE_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(title), BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        Stream.of(sections).forEach(form::add);
        form.add(actionRow());
        add(form, BorderLayout.NORTH);
    }

    private JPanel actionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        row.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        row.add(actionButton);
        return row;
    }

    private static JPanel headed(String heading, JComponent content) {
        JLabel title = new JLabel(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(title, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }
}
