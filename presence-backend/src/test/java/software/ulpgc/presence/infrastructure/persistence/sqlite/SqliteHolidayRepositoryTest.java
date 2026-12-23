package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteHolidayRepositoryTest {
    private static final Holiday CHRISTMAS = Holiday.forEveryWorkCenter(LocalDate.of(2026, 12, 25), "Christmas");
    private static final Holiday LOCAL_HOLIDAY = Holiday.forWorkCenter(LocalDate.of(2026, 12, 8), "Local holiday", "Head office");

    @TempDir
    Path temporaryFolder;

    private SqliteDatabase database;
    private SqliteHolidayRepository holidays;

    @BeforeEach
    void openRepository() {
        database = SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db"));
        holidays = new SqliteHolidayRepository(database);
    }

    @Test
    void holidaysAreListedInOrderOfDateWithTheirWorkCenter() {
        holidays.save(CHRISTMAS);
        holidays.save(LOCAL_HOLIDAY);
        assertEquals(List.of(LOCAL_HOLIDAY, CHRISTMAS), holidays.findAll());
    }

    @Test
    void emptyCalendarHasNoHolidays() {
        assertEquals(List.of(), holidays.findAll());
    }

    @Test
    void declaredHolidaysCannotBeModifiedNorDeleted() {
        holidays.save(CHRISTMAS);
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("UPDATE holidays SET name = 'Another name'")));
        assertThrows(PersistenceException.class,
                () -> database.write(session -> session.execute("DELETE FROM holidays")));
    }
}
