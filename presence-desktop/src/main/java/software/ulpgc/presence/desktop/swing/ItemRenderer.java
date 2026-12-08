package software.ulpgc.presence.desktop.swing;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import java.awt.Component;
import java.util.function.Function;

class ItemRenderer<T> implements ListCellRenderer<T> {
    private static final String NOTHING_SELECTED = " ";

    private final DefaultListCellRenderer textRenderer = new DefaultListCellRenderer();
    private final Function<T, String> textOf;

    ItemRenderer(Function<T, String> textOf) {
        this.textOf = textOf;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends T> list, T item, int index, boolean isSelected, boolean cellHasFocus) {
        String text = item == null ? NOTHING_SELECTED : textOf.apply(item);
        return textRenderer.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
    }
}
