package software.ulpgc.presence.infrastructure.http.json;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.model.schedule.ExampleSchedules;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.infrastructure.http.InvalidRequestException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleJsonTest {
    private final JsonCodec json = new JsonCodec();

    private Schedule throughJson(Schedule schedule) {
        return json.fromJson(json.toJson(ScheduleJson.from(schedule)), ScheduleJson.class).toSchedule();
    }

    @Test
    void everyScheduleTypeSurvivesTheTripThroughJson() {
        List.of(
                ExampleSchedules.officeFromEightToThree(),
                ExampleSchedules.restaurantForLunchAndDinner(),
                ExampleSchedules.hospitalRotatingShifts(),
                ExampleSchedules.hospitalGuardsInNovember()
        ).forEach(schedule -> assertEquals(schedule, throughJson(schedule)));
    }

    @Test
    void continuousScheduleIsWrittenWithItsWorkingDaysAndItsSlot() {
        assertEquals("{\"id\":\"office-continuous\",\"name\":\"Head office, Monday to Friday 08:00-15:00\",\"type\":\"CONTINUOUS\","
                        + "\"workingDays\":[\"MONDAY\",\"TUESDAY\",\"WEDNESDAY\",\"THURSDAY\",\"FRIDAY\"],"
                        + "\"slots\":[{\"start\":\"08:00\",\"end\":\"15:00\"}]}",
                json.toJson(ScheduleJson.from(ExampleSchedules.officeFromEightToThree())));
    }

    @Test
    void restDaysOfARotationAreWrittenAsRest() {
        String hospitalWard = json.toJson(ScheduleJson.from(ExampleSchedules.hospitalRotatingShifts()));
        assertTrue(hospitalWard.contains("{\"rest\":true}"));
        assertTrue(hospitalWard.contains("{\"rest\":false,\"name\":\"Night\",\"start\":\"23:00\",\"end\":\"07:00\"}"));
    }

    @Test
    void fullDayGuardEndsAtTheSameTimeItStarts() {
        String guards = json.toJson(ScheduleJson.from(ExampleSchedules.hospitalGuardsInNovember()));
        assertTrue(guards.contains("{\"date\":\"2026-11-07\",\"start\":\"08:00\",\"end\":\"08:00\"}"));
    }

    @Test
    void unknownScheduleTypeIsAnInvalidRequest() {
        ScheduleJson weekly = new ScheduleJson("shop", "Shop", "WEEKLY", null, null, null, null, null);
        assertThrows(InvalidRequestException.class, weekly::toSchedule);
    }

    @Test
    void splitScheduleWithoutSlotsIsIncomplete() {
        ScheduleJson withoutSlots = new ScheduleJson("shop", "Shop", "SPLIT", List.of("MONDAY"), null, null, null, null);
        assertThrows(MissingRequiredValueException.class, withoutSlots::toSchedule);
    }

    @Test
    void slotWithAnInvalidTimeIsAnInvalidRequest() {
        ScheduleJson wrongTime = new ScheduleJson("shop", "Shop", "CONTINUOUS", List.of("MONDAY"),
                List.of(new SlotJson("eight o'clock", "15:00")), null, null, null);
        assertThrows(InvalidRequestException.class, wrongTime::toSchedule);
    }

    @Test
    void truncatedJsonIsAnInvalidRequest() {
        assertThrows(InvalidRequestException.class, () -> json.fromJson("{\"id\":", ScheduleJson.class));
    }

    @Test
    void emptyBodyIsAnInvalidRequest() {
        assertThrows(InvalidRequestException.class, () -> json.fromJson("", ScheduleJson.class));
    }
}
