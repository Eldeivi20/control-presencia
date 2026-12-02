package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.domain.model.attendance.IncidentType;
import software.ulpgc.presence.infrastructure.http.json.AttendanceReportJson;
import software.ulpgc.presence.infrastructure.http.json.AuditEntryJson;
import software.ulpgc.presence.infrastructure.http.json.ClockEventJson;
import software.ulpgc.presence.infrastructure.http.json.EmployeeDailyAttendanceJson;
import software.ulpgc.presence.infrastructure.http.json.IncidentJson;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import java.util.Optional;

import static software.ulpgc.presence.infrastructure.http.RequestParameters.dateOf;
import static software.ulpgc.presence.infrastructure.http.RequestParameters.employeeIdOf;
import static software.ulpgc.presence.infrastructure.http.RequestParameters.periodOf;

class QueryRoutes implements RouteGroup {
    private final PresenceUseCases useCases;
    private final JsonReplier replier;

    QueryRoutes(PresenceUseCases useCases, JsonReplier replier) {
        this.useCases = useCases;
        this.replier = replier;
    }

    @Override
    public void registerIn(RoutesConfig routes) {
        routes.get("/api/employees/{employeeId}/attendance", this::attendanceReport);
        routes.get("/api/employees/{employeeId}/clock-events", this::clockEvents);
        routes.get("/api/incidents", this::incidents);
        routes.get("/api/presence", this::dailyOverview);
        routes.get("/api/audit", this::auditTrail);
    }

    private void attendanceReport(Context context) {
        replier.ok(context, AttendanceReportJson.from(useCases.queryAttendance().attendanceOf(employeeIdOf(context), periodOf(context))));
    }

    private void clockEvents(Context context) {
        replier.ok(context, useCases.queryClockEvents().clockEventsOf(employeeIdOf(context), periodOf(context)).stream()
                .map(ClockEventJson::from)
                .toList());
    }

    private void incidents(Context context) {
        Optional<IncidentType> type = Optional.ofNullable(context.queryParam("type"))
                .map(value -> HttpValues.enumValue(IncidentType.class, value, "query parameter type"));
        replier.ok(context, useCases.queryIncidents().incidentsIn(periodOf(context), type).stream()
                .map(IncidentJson::from)
                .toList());
    }

    private void dailyOverview(Context context) {
        replier.ok(context, useCases.queryDailyOverview().overviewOn(dateOf(context, "date")).stream()
                .map(EmployeeDailyAttendanceJson::from)
                .toList());
    }

    private void auditTrail(Context context) {
        replier.ok(context, useCases.queryAuditTrail().entriesIn(periodOf(context)).stream()
                .map(AuditEntryJson::from)
                .toList());
    }
}
