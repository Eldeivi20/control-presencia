package software.ulpgc.presence.infrastructure.persistence.sqlite;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

final class SqliteValues {
    private static final DateTimeFormatter SORTABLE_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private SqliteValues() {
    }

    static String sortableText(LocalDateTime dateTime) {
        return SORTABLE_DATE_TIME.format(dateTime);
    }

    static LocalDateTime dateTimeFrom(String sortableText) {
        return LocalDateTime.parse(sortableText, SORTABLE_DATE_TIME);
    }
}
