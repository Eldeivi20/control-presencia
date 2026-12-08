package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

import static software.ulpgc.presence.admin.view.AdministrationTexts.scheduleTypeOf;

public final class SchedulesTable {
    public static final List<String> COLUMNS = List.of("Código", "Nombre", "Tipo", "Detalle");

    private SchedulesTable() {
    }

    public static ResultTable of(List<Schedule> schedules) {
        return new ResultTable(COLUMNS, schedules.stream().map(SchedulesTable::rowOf).toList());
    }

    private static ResultRow rowOf(Schedule schedule) {
        return new ResultRow(List.of(schedule.id(), schedule.name(), scheduleTypeOf(schedule.type()), ScheduleDetails.of(schedule)), Tone.NEUTRAL);
    }
}
