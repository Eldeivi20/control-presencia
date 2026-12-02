package software.ulpgc.presence.infrastructure.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryEndpointsTest {
    private static final String LAST_TWO_WEEKS = "from=2026-11-11&to=2026-11-24";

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

    private static List<JsonObject> objectsOf(JsonArray array) {
        return StreamSupport.stream(array.spliterator(), false).map(JsonElement::getAsJsonObject).toList();
    }

    private static List<String> valuesOf(JsonArray array, String field) {
        return objectsOf(array).stream().map(object -> object.get(field).getAsString()).toList();
    }

    @Test
    void attendanceReportGivesEveryDayOfThePeriodAndItsTotals() {
        ApiResponse report = api.get("/api/employees/EMP-001/attendance?" + LAST_TWO_WEEKS);
        assertEquals(200, report.status());
        JsonObject body = report.object();
        assertEquals(14, body.getAsJsonArray("days").size());
        assertEquals(4200, body.get("expectedMinutes").getAsLong());
        assertEquals(3757, body.get("workedMinutes").getAsLong());
        assertEquals(-443, body.get("deviationMinutes").getAsLong());
        assertEquals(List.of("ABSENCE", "EARLY_DEPARTURE", "LATE_ARRIVAL"), valuesOf(body.getAsJsonArray("incidents"), "type"));
    }

    @Test
    void attendanceReportBeyondTheAssignmentPeriodCannotBeProcessed() {
        ApiResponse rejected = api.get("/api/employees/EMP-001/attendance?from=2026-10-01&to=2026-10-31");
        assertEquals(422, rejected.status());
        assertEquals("DATE_OUTSIDE_ASSIGNMENT_PERIOD", rejected.error());
    }

    @Test
    void attendanceReportOfTheEmployeeWithoutScheduleCannotBeProcessed() {
        ApiResponse rejected = api.get("/api/employees/EMP-005/attendance?" + LAST_TWO_WEEKS);
        assertEquals(422, rejected.status());
        assertEquals("SCHEDULE_NOT_ASSIGNED", rejected.error());
    }

    @Test
    void attendanceReportWithoutTheEndOfThePeriodIsIncomplete() {
        ApiResponse rejected = api.get("/api/employees/EMP-001/attendance?from=2026-11-11");
        assertEquals(400, rejected.status());
        assertEquals("MISSING_REQUIRED_VALUE", rejected.error());
    }

    @Test
    void periodEndingBeforeItStartsIsInvalid() {
        ApiResponse rejected = api.get("/api/employees/EMP-001/attendance?from=2026-11-24&to=2026-11-11");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_DATE_RANGE", rejected.error());
    }

    @Test
    void clockEventsOfADayAreListedInOrderWithTheirOrigin() {
        JsonArray clockEvents = api.get("/api/employees/EMP-001/clock-events?from=2026-11-24&to=2026-11-24").array();
        assertEquals(List.of("2026-11-24T07:57:00", "2026-11-24T15:02:00"), valuesOf(clockEvents, "occurredAt"));
        assertEquals(List.of("CLOCK_IN", "CLOCK_OUT"), valuesOf(clockEvents, "type"));
        assertEquals(List.of("INITIAL_DATA", "INITIAL_DATA"), valuesOf(clockEvents, "origin"));
    }

    @Test
    void lateArrivalsOfEveryEmployeeAreListed() {
        List<JsonObject> lateArrivals = objectsOf(api.get("/api/incidents?" + LAST_TWO_WEEKS + "&type=LATE_ARRIVAL").array());
        assertTrue(lateArrivals.stream().allMatch(incident -> incident.get("type").getAsString().equals("LATE_ARRIVAL")));
        assertTrue(lateArrivals.stream().anyMatch(incident ->
                incident.get("employeeId").getAsString().equals("EMP-001")
                        && incident.get("date").getAsString().equals("2026-11-23")
                        && incident.get("deviationMinutes").getAsLong() == 18));
    }

    @Test
    void unknownIncidentTypeIsAnInvalidRequest() {
        ApiResponse rejected = api.get("/api/incidents?" + LAST_TWO_WEEKS + "&type=LATE");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_REQUEST", rejected.error());
    }

    @Test
    void dailyOverviewGivesTheStatusOfEveryEmployee() {
        List<JsonObject> overview = objectsOf(api.get("/api/presence?date=2026-11-24").array());
        assertEquals(5, overview.size());
        assertEquals("COMPLIANT", overview.get(0).getAsJsonObject("attendance").get("status").getAsString());
        JsonObject withoutSchedule = overview.get(4);
        assertFalse(withoutSchedule.get("scheduleAssigned").getAsBoolean());
        assertFalse(withoutSchedule.has("attendance"));
    }

    @Test
    void dailyOverviewWithoutDateIsIncomplete() {
        ApiResponse rejected = api.get("/api/presence");
        assertEquals(400, rejected.status());
        assertEquals("MISSING_REQUIRED_VALUE", rejected.error());
    }

    @Test
    void auditTrailListsTheChangesMadeByTheInitialData() {
        List<JsonObject> entries = objectsOf(api.get("/api/audit?from=2026-11-25&to=2026-11-25").array());
        assertEquals("EMPLOYEE_REGISTERED", entries.getFirst().get("action").getAsString());
        assertEquals("EMP-001", entries.getFirst().get("subject").getAsString());
        assertTrue(entries.stream().anyMatch(entry -> entry.get("action").getAsString().equals("CLOCK_EVENT_REGISTERED")));
    }
}
