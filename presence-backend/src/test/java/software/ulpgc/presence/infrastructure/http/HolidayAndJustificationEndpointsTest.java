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

class HolidayAndJustificationEndpointsTest {
    private static final String WAITER_SICK_ON_TUESDAY_17 = """
            {"from": "2026-11-17", "to": "2026-11-17", "incidentType": "ABSENCE", "reason": "Baja médica"}""";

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

    private static boolean has(JsonObject object, String field, String value) {
        return object.has(field) && object.get(field).getAsString().equals(value);
    }

    @Test
    void holidayOfEveryWorkCenterIsDeclaredAndListed() {
        ApiResponse created = api.post("/api/holidays", """
                {"date": "2026-12-24", "name": "Nochebuena"}""");
        assertEquals(201, created.status());
        assertFalse(created.object().has("workCenter"));
        assertTrue(objectsOf(api.get("/api/holidays").array()).stream()
                .anyMatch(holiday -> has(holiday, "date", "2026-12-24") && has(holiday, "name", "Nochebuena")));
    }

    @Test
    void localHolidayKeepsItsWorkCenter() {
        ApiResponse created = api.post("/api/holidays", """
                {"date": "2026-12-07", "name": "Fiesta local", "workCenter": "Oficina central"}""");
        assertEquals(201, created.status());
        assertEquals("Oficina central", created.object().get("workCenter").getAsString());
    }

    @Test
    void holidayThatCoincidesWithAnotherOneIsAConflict() {
        api.post("/api/holidays", """
                {"date": "2026-12-07", "name": "Fiesta local", "workCenter": "Oficina central"}""");
        ApiResponse rejected = api.post("/api/holidays", """
                {"date": "2026-12-07", "name": "Puente"}""");
        assertEquals(409, rejected.status());
        assertEquals("HOLIDAY_ALREADY_DECLARED", rejected.error());
    }

    @Test
    void holidayOfAWorkCenterWithoutEmployeesIsNotFound() {
        ApiResponse rejected = api.post("/api/holidays", """
                {"date": "2026-12-07", "name": "Fiesta local", "workCenter": "Oficina centrl"}""");
        assertEquals(404, rejected.status());
        assertEquals("WORK_CENTER_NOT_FOUND", rejected.error());
    }

    @Test
    void holidayWithoutNameIsIncomplete() {
        ApiResponse rejected = api.post("/api/holidays", """
                {"date": "2026-12-07"}""");
        assertEquals(400, rejected.status());
        assertEquals("MISSING_REQUIRED_VALUE", rejected.error());
    }

    @Test
    void officeHolidayAppearsInTheAttendanceReportWithoutExpectedWork() {
        api.post("/api/holidays", """
                {"date": "2026-11-26", "name": "Fiesta local", "workCenter": "Oficina central"}""");
        JsonObject report = api.get("/api/employees/EMP-001/attendance?from=2026-11-26&to=2026-11-27").object();
        JsonObject thursday = report.getAsJsonArray("days").get(0).getAsJsonObject();
        assertEquals("HOLIDAY", thursday.get("status").getAsString());
        assertEquals("Fiesta local", thursday.get("holiday").getAsString());
        assertEquals(0, thursday.get("expectedMinutes").getAsLong());
        assertFalse(report.getAsJsonArray("days").get(1).getAsJsonObject().has("holiday"));
        assertEquals(420, report.get("expectedMinutes").getAsLong());
    }

    @Test
    void justificationIsRegisteredAndListedWithItsIncidentType() {
        ApiResponse created = api.post("/api/employees/EMP-002/justifications", WAITER_SICK_ON_TUESDAY_17);
        assertEquals(201, created.status());
        assertEquals("EMP-002", created.object().get("employeeId").getAsString());
        assertEquals("ABSENCE", created.object().get("incidentType").getAsString());
        List<JsonObject> justifications = objectsOf(api.get("/api/employees/EMP-002/justifications").array());
        assertTrue(justifications.stream().anyMatch(justification -> has(justification, "reason", "Baja médica")));
    }

    @Test
    void justifiedIncidentsCarryTheirReasonAndLeaveTheDayJustified() {
        api.post("/api/employees/EMP-002/justifications", WAITER_SICK_ON_TUESDAY_17);
        List<JsonObject> waiterAbsences = objectsOf(api.get("/api/incidents?from=2026-11-17&to=2026-11-17&type=ABSENCE").array()).stream()
                .filter(incident -> has(incident, "employeeId", "EMP-002"))
                .toList();
        assertEquals(2, waiterAbsences.size());
        assertTrue(waiterAbsences.stream().allMatch(incident -> has(incident, "justification", "Baja médica")));
        JsonObject waiterOnTuesday = objectsOf(api.get("/api/presence?date=2026-11-17").array()).get(1);
        assertEquals("JUSTIFIED", waiterOnTuesday.getAsJsonObject("attendance").get("status").getAsString());
    }

    @Test
    void justificationWithoutIncidentTypeCoversEveryIncidentOfItsDays() {
        ApiResponse created = api.post("/api/employees/EMP-001/justifications", """
                {"from": "2026-11-20", "to": "2026-11-20", "reason": "Huelga"}""");
        assertEquals(201, created.status());
        assertFalse(created.object().has("incidentType"));
        List<JsonObject> officeWorkerIncidents = objectsOf(api.get("/api/incidents?from=2026-11-20&to=2026-11-20").array()).stream()
                .filter(incident -> has(incident, "employeeId", "EMP-001"))
                .toList();
        assertEquals(List.of("EARLY_DEPARTURE"), officeWorkerIncidents.stream().map(incident -> incident.get("type").getAsString()).toList());
        assertTrue(has(officeWorkerIncidents.getFirst(), "justification", "Huelga"));
    }

    @Test
    void sameIncidentsCannotBeJustifiedTwice() {
        api.post("/api/employees/EMP-002/justifications", WAITER_SICK_ON_TUESDAY_17);
        ApiResponse rejected = api.post("/api/employees/EMP-002/justifications", """
                {"from": "2026-11-16", "to": "2026-11-18", "reason": "Asuntos propios"}""");
        assertEquals(409, rejected.status());
        assertEquals("OVERLAPPING_JUSTIFICATION", rejected.error());
    }

    @Test
    void justificationOfAnUnknownEmployeeIsNotFound() {
        ApiResponse rejected = api.post("/api/employees/EMP-999/justifications", WAITER_SICK_ON_TUESDAY_17);
        assertEquals(404, rejected.status());
        assertEquals("EMPLOYEE_NOT_FOUND", rejected.error());
    }

    @Test
    void justificationOfAnEmployeeWithoutScheduleCannotBeProcessed() {
        ApiResponse rejected = api.post("/api/employees/EMP-005/justifications", WAITER_SICK_ON_TUESDAY_17);
        assertEquals(422, rejected.status());
        assertEquals("SCHEDULE_NOT_ASSIGNED", rejected.error());
    }

    @Test
    void justificationBeforeTheAssignmentPeriodCannotBeProcessed() {
        ApiResponse rejected = api.post("/api/employees/EMP-001/justifications", """
                {"from": "2026-10-01", "to": "2026-10-02", "reason": "Vacaciones"}""");
        assertEquals(422, rejected.status());
        assertEquals("DATE_OUTSIDE_ASSIGNMENT_PERIOD", rejected.error());
    }

    @Test
    void unknownIncidentTypeIsAnInvalidRequest() {
        ApiResponse rejected = api.post("/api/employees/EMP-001/justifications", """
                {"from": "2026-11-20", "to": "2026-11-20", "incidentType": "COFFEE_BREAK", "reason": "Café"}""");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_REQUEST", rejected.error());
    }

    @Test
    void justificationWithoutReasonIsIncomplete() {
        ApiResponse rejected = api.post("/api/employees/EMP-001/justifications", """
                {"from": "2026-11-20", "to": "2026-11-20", "reason": " "}""");
        assertEquals(400, rejected.status());
        assertEquals("MISSING_REQUIRED_VALUE", rejected.error());
    }

    @Test
    void holidaysAndJustificationsAreAudited() {
        api.post("/api/holidays", """
                {"date": "2026-12-24", "name": "Nochebuena"}""");
        api.post("/api/employees/EMP-002/justifications", WAITER_SICK_ON_TUESDAY_17);
        List<JsonObject> entries = objectsOf(api.get("/api/audit?from=2026-11-25&to=2026-11-25").array());
        assertTrue(entries.stream().anyMatch(entry -> has(entry, "action", "HOLIDAY_DECLARED")
                && has(entry, "subject", "2026-12-24") && has(entry, "detail", "Nochebuena for every work center")));
        assertTrue(entries.stream().anyMatch(entry -> has(entry, "action", "INCIDENTS_JUSTIFIED")
                && has(entry, "subject", "EMP-002") && has(entry, "detail", "ABSENCE from 2026-11-17 to 2026-11-17: Baja médica")));
    }
}
