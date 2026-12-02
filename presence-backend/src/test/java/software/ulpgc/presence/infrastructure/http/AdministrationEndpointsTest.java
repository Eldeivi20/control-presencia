package software.ulpgc.presence.infrastructure.http;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdministrationEndpointsTest {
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

    private boolean listContainsId(ApiResponse response, String id) {
        return StreamSupport.stream(response.array().spliterator(), false)
                .anyMatch(element -> element.getAsJsonObject().get("id").getAsString().equals(id));
    }

    @Test
    void healthEndpointAnswersThatTheBackendIsUp() {
        ApiResponse health = api.get("/api/health");
        assertEquals(200, health.status());
        assertEquals("UP", health.object().get("status").getAsString());
    }

    @Test
    void testEmployeesAreListed() {
        ApiResponse employees = api.get("/api/employees");
        assertEquals(200, employees.status());
        assertEquals(5, employees.array().size());
        JsonObject officeWorker = employees.array().get(0).getAsJsonObject();
        assertEquals("EMP-001", officeWorker.get("id").getAsString());
        assertEquals("Oficinista de prueba", officeWorker.get("displayName").getAsString());
    }

    @Test
    void newEmployeeIsRegistered() {
        ApiResponse created = api.post("/api/employees", """
                {"id": "EMP-010", "displayName": "Dependienta de prueba", "workCenter": "Tienda"}""");
        assertEquals(201, created.status());
        assertEquals("EMP-010", created.object().get("id").getAsString());
        assertTrue(listContainsId(api.get("/api/employees"), "EMP-010"));
    }

    @Test
    void employeeWithAnExistingIdIsRejected() {
        ApiResponse duplicated = api.post("/api/employees", """
                {"id": "EMP-001", "displayName": "Otra persona", "workCenter": "Tienda"}""");
        assertEquals(409, duplicated.status());
        assertEquals("EMPLOYEE_ALREADY_EXISTS", duplicated.error());
    }

    @Test
    void employeeWithoutDisplayNameIsIncomplete() {
        ApiResponse incomplete = api.post("/api/employees", """
                {"id": "EMP-011", "workCenter": "Tienda"}""");
        assertEquals(400, incomplete.status());
        assertEquals("MISSING_REQUIRED_VALUE", incomplete.error());
    }

    @Test
    void splitScheduleIsDefinedAndListed() {
        ApiResponse created = api.post("/api/schedules", """
                {"id": "shop-split", "name": "Tienda: lunes a viernes", "type": "SPLIT",
                 "workingDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
                 "slots": [{"start": "10:00", "end": "14:00"}, {"start": "17:00", "end": "20:00"}]}""");
        assertEquals(201, created.status());
        assertEquals(2, created.object().getAsJsonArray("slots").size());
        assertTrue(listContainsId(api.get("/api/schedules"), "shop-split"));
    }

    @Test
    void rotatingScheduleKeepsItsRestDays() {
        ApiResponse created = api.post("/api/schedules", """
                {"id": "ward-b", "name": "Planta B", "type": "ROTATING_SHIFTS", "cycleStart": "2026-11-02",
                 "cycle": [{"name": "Mañana", "start": "07:00", "end": "15:00"}, {"rest": true}]}""");
        assertEquals(201, created.status());
        assertTrue(created.object().getAsJsonArray("cycle").get(1).getAsJsonObject().get("rest").getAsBoolean());
    }

    @Test
    void onCallScheduleIsDefinedWithItsGuards() {
        ApiResponse created = api.post("/api/schedules", """
                {"id": "icu-guards", "name": "Guardias UCI", "type": "ON_CALL",
                 "guards": [{"date": "2026-12-05", "start": "08:00", "end": "08:00"}]}""");
        assertEquals(201, created.status());
        assertEquals(1, created.object().getAsJsonArray("guards").size());
    }

    @Test
    void splitScheduleWithASingleSlotIsRejected() {
        ApiResponse rejected = api.post("/api/schedules", """
                {"id": "shop-one-slot", "name": "Tienda", "type": "SPLIT",
                 "workingDays": ["MONDAY"], "slots": [{"start": "10:00", "end": "14:00"}]}""");
        assertEquals(400, rejected.status());
        assertEquals("SPLIT_SCHEDULE_NEEDS_TWO_SLOTS", rejected.error());
    }

    @Test
    void unknownScheduleTypeIsAnInvalidRequest() {
        ApiResponse rejected = api.post("/api/schedules", """
                {"id": "shop", "name": "Tienda", "type": "WEEKLY"}""");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_REQUEST", rejected.error());
    }

    @Test
    void malformedJsonIsAnInvalidRequest() {
        ApiResponse rejected = api.post("/api/employees", "{\"id\": ");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_REQUEST", rejected.error());
    }

    @Test
    void scheduleIsAssignedToTheEmployeeWithoutSchedule() {
        ApiResponse created = api.post("/api/employees/EMP-005/assignments", """
                {"scheduleId": "office-continuous", "from": "2026-12-01", "to": "2026-12-31"}""");
        assertEquals(201, created.status());
        assertEquals("EMP-005", created.object().get("employeeId").getAsString());
        assertEquals(1, api.get("/api/employees/EMP-005/assignments").array().size());
    }

    @Test
    void assignmentOverlappingAnotherIsRejected() {
        ApiResponse rejected = api.post("/api/employees/EMP-001/assignments", """
                {"scheduleId": "restaurant-split", "from": "2026-12-01", "to": "2026-12-31"}""");
        assertEquals(409, rejected.status());
        assertEquals("OVERLAPPING_ASSIGNMENT", rejected.error());
    }

    @Test
    void assignmentOfAnUnknownScheduleIsNotFound() {
        ApiResponse rejected = api.post("/api/employees/EMP-005/assignments", """
                {"scheduleId": "missing", "from": "2026-12-01", "to": "2026-12-31"}""");
        assertEquals(404, rejected.status());
        assertEquals("SCHEDULE_NOT_FOUND", rejected.error());
    }

    @Test
    void assignmentWithAnInvalidDateIsAnInvalidRequest() {
        ApiResponse rejected = api.post("/api/employees/EMP-005/assignments", """
                {"scheduleId": "office-continuous", "from": "2026-13-01", "to": "2026-12-31"}""");
        assertEquals(400, rejected.status());
        assertEquals("INVALID_REQUEST", rejected.error());
    }

    @Test
    void unknownEndpointAnswersWithAJsonError() {
        ApiResponse missing = api.get("/api/unknown");
        assertEquals(404, missing.status());
        assertEquals("ENDPOINT_NOT_FOUND", missing.error());
    }
}
