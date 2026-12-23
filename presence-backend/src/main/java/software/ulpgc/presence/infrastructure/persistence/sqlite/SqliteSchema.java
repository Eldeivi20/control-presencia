package software.ulpgc.presence.infrastructure.persistence.sqlite;

import java.util.List;
import java.util.stream.Stream;

final class SqliteSchema {
    private static final List<String> TABLES = List.of(
            """
            CREATE TABLE IF NOT EXISTS employees (
                id TEXT PRIMARY KEY,
                display_name TEXT NOT NULL,
                work_center TEXT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS schedules (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                type TEXT NOT NULL CHECK (type IN ('CONTINUOUS', 'SPLIT', 'ROTATING_SHIFTS', 'ON_CALL')),
                working_days TEXT,
                cycle_start TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS schedule_daily_slots (
                schedule_id TEXT NOT NULL REFERENCES schedules (id) ON DELETE CASCADE,
                position INTEGER NOT NULL,
                start_time TEXT NOT NULL,
                length TEXT NOT NULL,
                PRIMARY KEY (schedule_id, position)
            )""",
            """
            CREATE TABLE IF NOT EXISTS schedule_rotation_days (
                schedule_id TEXT NOT NULL REFERENCES schedules (id) ON DELETE CASCADE,
                position INTEGER NOT NULL,
                shift_name TEXT,
                start_time TEXT,
                length TEXT,
                PRIMARY KEY (schedule_id, position)
            )""",
            """
            CREATE TABLE IF NOT EXISTS schedule_guards (
                schedule_id TEXT NOT NULL REFERENCES schedules (id) ON DELETE CASCADE,
                guard_date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                length TEXT NOT NULL,
                PRIMARY KEY (schedule_id, guard_date, start_time)
            )""",
            """
            CREATE TABLE IF NOT EXISTS schedule_assignments (
                employee_id TEXT NOT NULL REFERENCES employees (id),
                schedule_id TEXT NOT NULL REFERENCES schedules (id),
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL,
                PRIMARY KEY (employee_id, start_date)
            )""",
            """
            CREATE TABLE IF NOT EXISTS clock_events (
                id TEXT PRIMARY KEY,
                employee_id TEXT NOT NULL REFERENCES employees (id),
                occurred_at TEXT NOT NULL,
                type TEXT NOT NULL CHECK (type IN ('CLOCK_IN', 'CLOCK_OUT')),
                origin TEXT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS holidays (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                holiday_date TEXT NOT NULL,
                name TEXT NOT NULL,
                work_center TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS justifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id TEXT NOT NULL REFERENCES employees (id),
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL,
                incident_type TEXT CHECK (incident_type IN ('LATE_ARRIVAL', 'EARLY_DEPARTURE', 'ABSENCE', 'MISSING_CLOCK_OUT', 'WORK_OUTSIDE_SCHEDULE')),
                reason TEXT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS audit_trail (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                recorded_at TEXT NOT NULL,
                action TEXT NOT NULL,
                subject TEXT NOT NULL,
                detail TEXT NOT NULL
            )""");

    private static final List<String> INDEXES = List.of(
            "CREATE INDEX IF NOT EXISTS clock_events_by_employee_and_time ON clock_events (employee_id, occurred_at)",
            "CREATE INDEX IF NOT EXISTS holidays_by_date ON holidays (holiday_date)",
            "CREATE INDEX IF NOT EXISTS justifications_by_employee ON justifications (employee_id, start_date)",
            "CREATE INDEX IF NOT EXISTS audit_trail_by_time ON audit_trail (recorded_at)");

    private static final List<String> APPEND_ONLY_TABLES = List.of("clock_events", "holidays", "justifications", "audit_trail");

    private SqliteSchema() {
    }

    static List<String> statements() {
        return Stream.concat(Stream.of(TABLES, INDEXES), APPEND_ONLY_TABLES.stream().map(SqliteSchema::appendOnly))
                .flatMap(List::stream)
                .toList();
    }

    private static List<String> appendOnly(String table) {
        return List.of(
                "CREATE TRIGGER IF NOT EXISTS " + table + "_cannot_be_updated BEFORE UPDATE ON " + table
                        + " BEGIN SELECT RAISE(ABORT, '" + table + " is append-only'); END",
                "CREATE TRIGGER IF NOT EXISTS " + table + "_cannot_be_deleted BEFORE DELETE ON " + table
                        + " BEGIN SELECT RAISE(ABORT, '" + table + " is append-only'); END");
    }
}
