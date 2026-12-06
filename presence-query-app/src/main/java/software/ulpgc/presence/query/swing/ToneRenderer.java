package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.desktop.swing.ToneColors;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

class ToneRenderer extends DefaultTableCellRenderer {
    private static final int HORIZONTAL_PADDING = 6;

    private final ResultTableModel model;

    ToneRenderer(ResultTableModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) setForeground(ToneColors.of(model.toneOf(row)));
        setBorder(BorderFactory.createEmptyBorder(0, HORIZONTAL_PADDING, 0, HORIZONTAL_PADDING));
        return this;
    }
}
