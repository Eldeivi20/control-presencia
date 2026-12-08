package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.desktop.view.ResultTable;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.util.List;
import java.util.stream.IntStream;

public class ResultTableView extends JScrollPane {
    private static final int ROW_PADDING = 8;
    private static final int COLUMN_PADDING = 12;
    private static final int WIDEST_KEPT_COLUMN = 480;
    private static final int NARROWEST_LAST_COLUMN = 60;

    private final ResultTableModel model;
    private final JTable table;

    public ResultTableView(List<String> columns) {
        this.model = new ResultTableModel(ResultTable.empty(columns));
        this.table = new JTable(model);
        table.setDefaultRenderer(Object.class, new ToneRenderer(model));
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + ROW_PADDING);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        setViewportView(table);
        fitColumnsToContent();
    }

    public void display(ResultTable result) {
        model.display(result);
        fitColumnsToContent();
    }

    private void fitColumnsToContent() {
        int lastColumn = table.getColumnCount() - 1;
        IntStream.rangeClosed(0, lastColumn).forEach(column -> {
            int contentWidth = widestCellOf(column) + COLUMN_PADDING;
            TableColumn tableColumn = table.getColumnModel().getColumn(column);
            int keptWidth = column == lastColumn ? NARROWEST_LAST_COLUMN : WIDEST_KEPT_COLUMN;
            tableColumn.setMinWidth(Math.min(contentWidth, keptWidth));
            tableColumn.setPreferredWidth(contentWidth);
        });
    }

    private int widestCellOf(int column) {
        return IntStream.range(0, table.getRowCount())
                .map(row -> table.prepareRenderer(table.getCellRenderer(row, column), row, column).getPreferredSize().width)
                .reduce(headerWidthOf(column), Math::max);
    }

    private int headerWidthOf(int column) {
        TableCellRenderer renderer = table.getTableHeader().getDefaultRenderer();
        return renderer.getTableCellRendererComponent(table, table.getColumnName(column), false, false, -1, column).getPreferredSize().width;
    }
}
