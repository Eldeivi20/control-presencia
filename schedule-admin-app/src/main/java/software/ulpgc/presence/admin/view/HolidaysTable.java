package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dayOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.workCenterOf;

public final class HolidaysTable {
    public static final List<String> COLUMNS = List.of("Fecha", "Festivo", "Centro de trabajo");

    private HolidaysTable() {
    }

    public static ResultTable of(List<Holiday> holidays) {
        return new ResultTable(COLUMNS, holidays.stream()
                .sorted(Comparator.comparing(Holiday::date))
                .map(HolidaysTable::rowOf)
                .toList());
    }

    private static ResultRow rowOf(Holiday holiday) {
        return new ResultRow(List.of(dayOf(holiday.date()), holiday.name(), workCenterOf(holiday)), Tone.NEUTRAL);
    }
}
