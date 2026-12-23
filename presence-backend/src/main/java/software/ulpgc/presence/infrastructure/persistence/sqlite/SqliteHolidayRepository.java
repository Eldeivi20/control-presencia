package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.HolidayRepository;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SqliteHolidayRepository implements HolidayRepository {
    private final SqliteDatabase database;

    public SqliteHolidayRepository(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void save(Holiday holiday) {
        database.write(session -> session.execute(
                "INSERT INTO holidays (holiday_date, name, work_center) VALUES (?, ?, ?)",
                holiday.date().toString(),
                holiday.name(),
                holiday.workCenter().orElse(null)));
    }

    @Override
    public List<Holiday> findAll() {
        return database.read(session -> session.query(
                "SELECT holiday_date, name, work_center FROM holidays ORDER BY holiday_date, id",
                SqliteHolidayRepository::holidayFrom));
    }

    private static Holiday holidayFrom(ResultSet row) throws SQLException {
        return new Holiday(
                LocalDate.parse(row.getString("holiday_date")),
                row.getString("name"),
                Optional.ofNullable(row.getString("work_center")));
    }
}
