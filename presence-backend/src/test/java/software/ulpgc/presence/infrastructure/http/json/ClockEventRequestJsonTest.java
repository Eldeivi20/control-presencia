package software.ulpgc.presence.infrastructure.http.json;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.domain.exceptions.MissingRequiredValueException;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.infrastructure.http.InvalidRequestException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClockEventRequestJsonTest {
    private static final EmployeeId OFFICE_WORKER = new EmployeeId("EMP-001");

    @Test
    void originDefaultsToTheHttpApiAndTheTimeToTheCurrentOne() {
        ClockEventRequest request = new ClockEventRequestJson("CLOCK_IN", null, null).toRequestOf(OFFICE_WORKER);
        assertEquals(ClockEventType.CLOCK_IN, request.type());
        assertEquals(ClockEventOrigin.HTTP_API, request.origin());
        assertEquals(Optional.empty(), request.occurredAt());
    }

    @Test
    void correctionKeepsItsOriginAndItsTime() {
        ClockEventRequest correction = new ClockEventRequestJson("CLOCK_OUT", "MANUAL_CORRECTION", "2026-11-23T15:00:00")
                .toRequestOf(OFFICE_WORKER);
        assertEquals(ClockEventOrigin.MANUAL_CORRECTION, correction.origin());
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 23, 15, 0)), correction.occurredAt());
    }

    @Test
    void requestWithoutTypeIsIncomplete() {
        assertThrows(MissingRequiredValueException.class,
                () -> new ClockEventRequestJson(null, null, null).toRequestOf(OFFICE_WORKER));
    }

    @Test
    void unknownOriginIsAnInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> new ClockEventRequestJson("CLOCK_IN", "SMARTWATCH", null).toRequestOf(OFFICE_WORKER));
    }
}
