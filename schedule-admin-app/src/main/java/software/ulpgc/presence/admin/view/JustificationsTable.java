package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.incidentsCoveredBy;

public final class JustificationsTable {
    public static final List<String> COLUMNS = List.of("Desde", "Hasta", "Incidencias", "Motivo");

    private JustificationsTable() {
    }

    public static ResultTable of(List<Justification> justifications) {
        return new ResultTable(COLUMNS, justifications.stream()
                .sorted(Comparator.comparing(Justification::from))
                .map(JustificationsTable::rowOf)
                .toList());
    }

    private static ResultRow rowOf(Justification justification) {
        return new ResultRow(List.of(
                dateOf(justification.from()),
                dateOf(justification.to()),
                incidentsCoveredBy(justification),
                justification.reason()), Tone.NEUTRAL);
    }
}
