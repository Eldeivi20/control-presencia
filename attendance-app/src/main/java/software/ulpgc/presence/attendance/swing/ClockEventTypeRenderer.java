package software.ulpgc.presence.attendance.swing;

import software.ulpgc.presence.attendance.view.SpanishTexts;
import software.ulpgc.presence.client.model.ClockEventType;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

class ClockEventTypeRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof ClockEventType type) setText(SpanishTexts.clockTypeOf(type));
        return this;
    }
}
