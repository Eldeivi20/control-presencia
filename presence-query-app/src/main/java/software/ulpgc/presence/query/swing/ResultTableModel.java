package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.desktop.view.Tone;
import software.ulpgc.presence.query.view.ResultTable;

import javax.swing.table.AbstractTableModel;

class ResultTableModel extends AbstractTableModel {
    private ResultTable result;

    ResultTableModel(ResultTable result) {
        this.result = result;
    }

    void display(ResultTable newResult) {
        result = newResult;
        fireTableStructureChanged();
    }

    Tone toneOf(int row) {
        return result.rows().get(row).tone();
    }

    @Override
    public int getRowCount() {
        return result.rows().size();
    }

    @Override
    public int getColumnCount() {
        return result.columns().size();
    }

    @Override
    public String getColumnName(int column) {
        return result.columns().get(column);
    }

    @Override
    public Object getValueAt(int row, int column) {
        return result.rows().get(row).cells().get(column);
    }
}
