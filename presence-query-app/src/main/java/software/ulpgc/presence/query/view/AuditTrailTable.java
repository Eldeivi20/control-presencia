package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.AuditEntry;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static software.ulpgc.presence.desktop.view.SpanishTexts.auditActionOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.dateTimeOf;

public final class AuditTrailTable {
    public static final List<String> COLUMNS = List.of("Registrado", "Acción", "Sobre", "Detalle");

    private AuditTrailTable() {
    }

    public static ResultTable of(List<AuditEntry> entries) {
        return new ResultTable(COLUMNS, entries.stream().map(AuditTrailTable::rowOf).toList());
    }

    private static ResultRow rowOf(AuditEntry entry) {
        return new ResultRow(List.of(dateTimeOf(entry.recordedAt()), auditActionOf(entry.action()), entry.subject(), entry.detail()), Tone.NEUTRAL);
    }
}
