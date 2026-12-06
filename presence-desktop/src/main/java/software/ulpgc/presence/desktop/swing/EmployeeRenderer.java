package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

public class EmployeeRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Employee employee)
            setText(SpanishTexts.employeeOf(employee) + " (" + employee.workCenter() + ")");
        return this;
    }
}
