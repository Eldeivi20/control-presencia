package software.ulpgc.presence.admin.swing;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.stream.Stream;

class FormGrid extends JPanel {
    private static final int GAP = 8;
    private static final Insets LABEL_MARGIN = new Insets(GAP / 2, 0, GAP / 2, GAP);
    private static final Insets FIELDS_MARGIN = new Insets(GAP / 2, 0, GAP / 2, 0);
    private static final Color HINT_COLOR = Color.GRAY;

    private final GridBagLayout layout;
    private int rows;
    private int widestLabel;

    FormGrid() {
        this(new GridBagLayout());
    }

    private FormGrid(GridBagLayout layout) {
        super(layout);
        this.layout = layout;
    }

    static JLabel hint(String text) {
        JLabel hint = new JLabel(text);
        hint.setForeground(HINT_COLOR);
        return hint;
    }

    static void alignLabelsOf(FormGrid... grids) {
        int widestLabel = Stream.of(grids).mapToInt(grid -> grid.widestLabel).max().orElse(0);
        Stream.of(grids).forEach(grid -> grid.layout.columnWidths = new int[]{widestLabel + LABEL_MARGIN.right});
    }

    FormGrid withRow(String text, JComponent... fields) {
        JLabel label = new JLabel(text);
        widestLabel = Math.max(widestLabel, label.getPreferredSize().width);
        add(label, cell(0, 0, LABEL_MARGIN));
        add(inLine(fields), cell(1, 1, FIELDS_MARGIN));
        rows++;
        return this;
    }

    private GridBagConstraints cell(int column, double horizontalWeight, Insets margin) {
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = column;
        cell.gridy = rows;
        cell.weightx = horizontalWeight;
        cell.anchor = GridBagConstraints.LINE_START;
        cell.insets = margin;
        return cell;
    }

    private static JPanel inLine(JComponent... fields) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        for (int position = 0; position < fields.length; position++) {
            if (position > 0) line.add(Box.createHorizontalStrut(GAP));
            line.add(fields[position]);
        }
        return line;
    }
}
