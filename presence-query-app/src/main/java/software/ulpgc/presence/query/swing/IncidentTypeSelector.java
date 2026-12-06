package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.SpanishTexts;
import software.ulpgc.presence.query.view.IncidentTypeSelection;

import javax.swing.JComboBox;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

class IncidentTypeSelector extends JComboBox<String> implements IncidentTypeSelection {
    private static final String ANY_TYPE = "Todas";
    private static final int ANY_TYPE_POSITION = 0;
    private static final List<IncidentType> TYPES = List.of(IncidentType.values());

    IncidentTypeSelector() {
        super(Stream.concat(Stream.of(ANY_TYPE), TYPES.stream().map(SpanishTexts::incidentTypeOf)).toArray(String[]::new));
    }

    @Override
    public Optional<IncidentType> selectedIncidentType() {
        int position = getSelectedIndex();
        return position == ANY_TYPE_POSITION ? Optional.empty() : Optional.of(TYPES.get(position - 1));
    }
}
