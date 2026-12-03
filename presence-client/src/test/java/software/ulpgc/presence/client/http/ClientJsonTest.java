package software.ulpgc.presence.client.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.Slot;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientJsonTest {
    private final Gson gson = ClientJson.gson();

    @Test
    void continuousScheduleIsWrittenAsTheContractExpects() {
        Schedule office = Schedule.continuous("office-continuous", "Oficina", List.of(MONDAY, FRIDAY),
                new Slot(LocalTime.of(8, 0), LocalTime.of(15, 0)));
        assertEquals("{\"id\":\"office-continuous\",\"name\":\"Oficina\",\"type\":\"CONTINUOUS\","
                + "\"workingDays\":[\"MONDAY\",\"FRIDAY\"],\"slots\":[{\"start\":\"08:00\",\"end\":\"15:00\"}]}", gson.toJson(office));
    }

    @Test
    void clockEventAtTheCurrentTimeIsSentWithoutTime() {
        assertEquals("{\"type\":\"CLOCK_IN\",\"origin\":\"ATTENDANCE_APP\"}",
                gson.toJson(new ClockEventPayload(ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP, null)));
    }

    @Test
    void correctionIsSentWithItsTimeIncludingSeconds() {
        assertEquals("{\"type\":\"CLOCK_OUT\",\"origin\":\"MANUAL_CORRECTION\",\"occurredAt\":\"2026-11-23T15:00:00\"}",
                gson.toJson(new ClockEventPayload(ClockEventType.CLOCK_OUT, ClockEventOrigin.MANUAL_CORRECTION,
                        LocalDateTime.of(2026, 11, 23, 15, 0))));
    }

    @Test
    void dailyAttendanceIsReadWithItsTypes() {
        DailyAttendance lateDay = gson.fromJson("""
                {"employeeId": "EMP-001", "date": "2026-11-23", "status": "WITH_INCIDENTS",
                 "expected": [{"start": "2026-11-23T08:00:00", "end": "2026-11-23T15:00:00"}],
                 "worked": [{"start": "2026-11-23T08:18:00", "end": "2026-11-23T15:02:00"}],
                 "expectedMinutes": 420, "workedMinutes": 404, "deviationMinutes": -16,
                 "incidents": [{"employeeId": "EMP-001", "date": "2026-11-23", "type": "LATE_ARRIVAL", "deviationMinutes": 18}]}""",
                DailyAttendance.class);
        assertEquals(DailyStatus.WITH_INCIDENTS, lateDay.status());
        assertEquals(LocalDateTime.of(2026, 11, 23, 8, 18), lateDay.worked().getFirst().start());
        assertEquals(-16, lateDay.deviationMinutes());
        assertEquals(IncidentType.LATE_ARRIVAL, lateDay.incidents().getFirst().type());
        assertEquals(Optional.empty(), lateDay.openClockIn());
    }
}
