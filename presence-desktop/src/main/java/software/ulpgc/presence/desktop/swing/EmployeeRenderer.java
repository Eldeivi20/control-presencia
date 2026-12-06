package software.ulpgc.presence.desktop.swing;

import software.ulpgc.presence.client.model.Employee;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

public class EmployeeRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Employee employee)
            setText(employee.id() + " · " + employee.displayName() + " (" + employee.workCenter() + ")");
        return this;
    }
}
