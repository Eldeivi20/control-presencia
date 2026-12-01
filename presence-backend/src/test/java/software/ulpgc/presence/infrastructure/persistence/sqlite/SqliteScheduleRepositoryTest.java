package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class SqliteScheduleRepositoryTest {
    @TempDir
    Path temporaryFolder;

    private SqliteScheduleRepository schedules;

    @BeforeEach
    void openRepository() {
        schedules = new SqliteScheduleRepository(SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db")));
    }

    private Optional<Schedule> savedAndReadAgain(Schedule schedule) {
        schedules.save(schedule);
        return schedules.findById(schedule.id());
    }

    @Test
    void continuousScheduleKeepsItsWorkingDaysAndItsSlot() {
        Schedule office = ExampleSchedules.officeFromEightToThree();
        assertEquals(Optional.of(office), savedAndReadAgain(office));
    }

    @Test
    void splitScheduleKeepsBothSlotsIncludingTheOneEndingAtMidnight() {
        Schedule restaurant = ExampleSchedules.restaurantForLunchAndDinner();
        assertEquals(Optional.of(restaurant), savedAndReadAgain(restaurant));
    }

    @Test
    void rotatingScheduleKeepsItsCycleOfShiftsAndRestDays() {
        Schedule hospitalWard = ExampleSchedules.hospitalRotatingShifts();
        assertEquals(Optional.of(hospitalWard), savedAndReadAgain(hospitalWard));
    }

    @Test
    void onCallScheduleKeepsEveryGuardWithItsLength() {
        Schedule emergencyGuards = ExampleSchedules.hospitalGuardsInNovember();
        assertEquals(Optional.of(emergencyGuards), savedAndReadAgain(emergencyGuards));
    }

    @Test
    void schedulesAreListedById() {
        schedules.save(ExampleSchedules.restaurantForLunchAndDinner());
        schedules.save(ExampleSchedules.officeFromEightToThree());
        schedules.save(ExampleSchedules.hospitalGuardsInNovember());
        schedules.save(ExampleSchedules.hospitalRotatingShifts());
        List<String> ids = schedules.findAll().stream().map(schedule -> schedule.id().value()).toList();
        assertEquals(List.of("hospital-guards-november", "hospital-rotating-shifts", "office-continuous", "restaurant-split"), ids);
    }

    @Test
    void unknownScheduleIsNotFound() {
        assertEquals(Optional.empty(), schedules.findById(new ScheduleId("missing")));
    }

    @Test
    void savingAgainReplacesThePreviousDefinition() {
        schedules.save(ExampleSchedules.restaurantForLunchAndDinner());
        Schedule shopHours = SplitSchedule.of(new ScheduleId("restaurant-split"), "Shop hours",
                WorkingDays.mondayToFriday(), List.of(hours(10, 14), hours(17, 21)));
        assertEquals(Optional.of(shopHours), savedAndReadAgain(shopHours));
    }
}
