package software.ulpgc.presence.desktop.swing;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import java.awt.Dimension;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class ItemSelector<T> extends JComboBox<T> {
    private static final int WIDTH_WHILE_EMPTY = 240;

    private final DefaultComboBoxModel<T> items;
    private final Function<T, String> idOf;

    public ItemSelector(Function<T, String> idOf, Function<T, String> textOf) {
        this(new DefaultComboBoxModel<>(), idOf, textOf);
    }

    private ItemSelector(DefaultComboBoxModel<T> items, Function<T, String> idOf, Function<T, String> textOf) {
        super(items);
        this.items = items;
        this.idOf = idOf;
        setRenderer(new ItemRenderer<>(textOf));
    }

    public Optional<T> selectedItem() {
        int position = getSelectedIndex();
        return position < 0 ? Optional.empty() : Optional.of(getItemAt(position));
    }

    public Optional<String> selectedItemId() {
        return selectedItem().map(idOf);
    }

    public void showItems(List<T> newItems) {
        Optional<String> previouslySelected = selectedItemId();
        items.removeAllElements();
        items.addAll(newItems);
        newItems.stream()
                .filter(item -> previouslySelected.filter(idOf.apply(item)::equals).isPresent())
                .findFirst()
                .or(() -> newItems.stream().findFirst())
                .ifPresent(items::setSelectedItem);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferred = super.getPreferredSize();
        return getItemCount() == 0 ? new Dimension(Math.max(preferred.width, WIDTH_WHILE_EMPTY), preferred.height) : preferred;
    }
}
