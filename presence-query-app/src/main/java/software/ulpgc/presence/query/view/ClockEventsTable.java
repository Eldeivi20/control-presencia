package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static software.ulpgc.presence.desktop.view.SpanishTexts.clockTypeOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.dayOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.originOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.timeOf;

public final class ClockEventsTable {
    public static final List<String> COLUMNS = List.of("Día", "Hora", "Fichaje", "Origen");

    private ClockEventsTable() {
    }

    public static ResultTable of(List<ClockEvent> clockEvents) {
        return new ResultTable(COLUMNS, clockEvents.stream().map(ClockEventsTable::rowOf).toList());
    }

    private static ResultRow rowOf(ClockEvent event) {
        return new ResultRow(
                List.of(dayOf(event.occurredAt().toLocalDate()), timeOf(event.occurredAt()), clockTypeOf(event.type()), originOf(event.origin())),
                event.origin() == ClockEventOrigin.MANUAL_CORRECTION ? Tone.ATTENTION : Tone.NEUTRAL);
    }
}
