package software.ulpgc.presence.desktop.view;

import java.util.List;

public record ResultTable(List<String> columns, List<ResultRow> rows) {
    public static final String NO_VALUE = "—";

    public static ResultTable empty(List<String> columns) {
        return new ResultTable(columns, List.of());
    }
}
