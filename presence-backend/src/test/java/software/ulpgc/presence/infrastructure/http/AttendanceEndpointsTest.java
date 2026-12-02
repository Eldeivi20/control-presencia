package software.ulpgc.presence.infrastructure.http;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceEndpointsTest {
    private static final String OFFICE_WORKER_CLOCK_EVENTS = "/api/employees/EMP-001/clock-events";
    private static final String CLOCK_IN_FROM_THE_ATTENDANCE_APP = """
            {"type": "CLOCK_IN", "origin": "ATTENDANCE_APP"}""";

    @TempDir
    Path temporaryFolder;

    private RunningBackend backend;
    private ApiClient api;

    @BeforeEach
    void startBackend() {
        backend = RunningBackend.withInitialDataIn(temporaryFolder);
        api = backend.client();
    }

    @AfterEach
    void stopBackend() {
        backend.close();
    }

    @Test
    void clockInIsRegisteredAtTheCurrentTimeWithItsOrigin() {
        ApiResponse created = api.post(OFFICE_WORKER_CLOCK_EVENTS, CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        assertEquals(201, created.status());
        assertEquals("2026-11-25T10:00:00", created.object().get("occurredAt").getAsString());
        assertEquals("CLOCK_IN", created.object().get("type").getAsString());
        assertEquals("ATTENDANCE_APP", created.object().get("origin").getAsString());
    }

    @Test
    void originDefaultsToTheHttpApi() {
        ApiResponse created = api.post(OFFICE_WORKER_CLOCK_EVENTS, """
                {"type": "CLOCK_IN"}""");
        assertEquals("HTTP_API", created.object().get("origin").getAsString());
    }

    @Test
    void presenceShowsTheOpenClockInAndTheLateArrival() {
        api.post(OFFICE_WORKER_CLOCK_EVENTS, CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        JsonObject presence = api.get("/api/employees/EMP-001/presence").object();
        assertTrue(presence.get("clockedIn").getAsBoolean());
        assertEquals("2026-11-25T10:00:00", presence.get("clockedInSince").getAsString());
        JsonObject workday = presence.getAsJsonObject("currentWorkday");
        assertEquals("PRESENT", workday.get("status").getAsString());
        JsonObject lateArrival = workday.getAsJsonArray("incidents").get(0).getAsJsonObject();
        assertEquals("LATE_ARRIVAL", lateArrival.get("type").getAsString());
        assertEquals(120, lateArrival.get("deviationMinutes").getAsLong());
    }

    @Test
    void employeeWhoHasNotClockedInYetIsAbsent() {
        JsonObject presence = api.get("/api/employees/EMP-001/presence").object();
        assertFalse(presence.get("clockedIn").getAsBoolean());
        assertEquals("ABSENT", presence.getAsJsonObject("currentWorkday").get("status").getAsString());
    }

    @Test
    void secondClockInIsADuplicate() {
        api.post(OFFICE_WORKER_CLOCK_EVENTS, CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        ApiResponse duplicated = api.post(OFFICE_WORKER_CLOCK_EVENTS, CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        assertEquals(409, duplicated.status());
        assertEquals("DUPLICATE_CLOCK_IN", duplicated.error());
    }

    @Test
    void clockOutWithoutAPreviousClockInIsRejected() {
        ApiResponse rejected = api.post(OFFICE_WORKER_CLOCK_EVENTS, """
                {"type": "CLOCK_OUT", "origin": "ATTENDANCE_APP"}""");
        assertEquals(409, rejected.status());
        assertEquals("CLOCK_OUT_WITHOUT_CLOCK_IN", rejected.error());
    }

    @Test
    void unknownEmployeeCannotClockIn() {
        ApiResponse rejected = api.post("/api/employees/EMP-999/clock-events", CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        assertEquals(404, rejected.status());
        assertEquals("EMPLOYEE_NOT_FOUND", rejected.error());
    }

    @Test
    void employeeWithoutScheduleCannotClockIn() {
        ApiResponse rejected = api.post("/api/employees/EMP-005/clock-events", CLOCK_IN_FROM_THE_ATTENDANCE_APP);
        assertEquals(422, rejected.status());
        assertEquals("SCHEDULE_NOT_ASSIGNED", rejected.error());
    }

    @Test
    void earlierTimeIsRegisteredAsACorrection() {
        ApiResponse created = api.post(OFFICE_WORKER_CLOCK_EVENTS, """
                {"type": "CLOCK_IN", "origin": "MANUAL_CORRECTION", "occurredAt": "2026-11-25T07:58:00"}""");
        assertEquals(201, created.status());
        assertEquals("2026-11-25T07:58:00", created.object().get("occurredAt").getAsString());
        assertEquals("MANUAL_CORRECTION", created.object().get("origin").getAsString());
    }

    @Test
    void clockEventInTheFutureIsRejected() {
        ApiResponse rejected = api.post(OFFICE_WORKER_CLOCK_EVENTS, """
                {"type": "CLOCK_IN", "occurredAt": "2026-11-25T11:00:00"}""");
        assertEquals(409, rejected.status());
        assertEquals("CLOCK_EVENT_IN_THE_FUTURE", rejected.error());
    }

    @Test
    void clockEventWithoutTypeIsIncomplete() {
        ApiResponse rejected = api.post(OFFICE_WORKER_CLOCK_EVENTS, "{}");
        assertEquals(400, rejected.status());
        assertEquals("MISSING_REQUIRED_VALUE", rejected.error());
    }

    @Test
    void employeeWithoutScheduleHasNoCurrentWorkday() {
        JsonObject presence = api.get("/api/employees/EMP-005/presence").object();
        assertFalse(presence.get("clockedIn").getAsBoolean());
        assertFalse(presence.has("currentWorkday"));
    }
}
