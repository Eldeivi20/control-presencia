package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.EmployeeDailyAttendance;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;
import java.util.stream.Stream;

import static software.ulpgc.presence.desktop.view.SpanishTexts.employeeOf;

public final class DailyOverviewTable {
    public static final List<String> COLUMNS = Stream.concat(Stream.of("Persona", "Centro"), WorkdayCells.COLUMNS.stream()).toList();

    private DailyOverviewTable() {
    }

    public static ResultTable of(List<EmployeeDailyAttendance> overview) {
        return new ResultTable(COLUMNS, overview.stream().map(DailyOverviewTable::rowOf).toList());
    }

    private static ResultRow rowOf(EmployeeDailyAttendance entry) {
        List<String> workdayCells = entry.workday().map(WorkdayCells::of).orElseGet(WorkdayCells::withoutSchedule);
        Tone tone = entry.workday().map(day -> Tone.of(day.status())).orElse(Tone.NEUTRAL);
        Stream<String> employeeCells = Stream.of(employeeOf(entry.employee()), entry.employee().workCenter());
        return new ResultRow(Stream.concat(employeeCells, workdayCells.stream()).toList(), tone);
    }
}
