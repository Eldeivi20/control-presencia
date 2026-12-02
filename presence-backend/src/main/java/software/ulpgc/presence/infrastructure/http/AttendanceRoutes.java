package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.infrastructure.http.json.ClockEventJson;
import software.ulpgc.presence.infrastructure.http.json.ClockEventRequestJson;
import software.ulpgc.presence.infrastructure.http.json.CurrentPresenceJson;
import software.ulpgc.presence.infrastructure.http.json.JsonCodec;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import static software.ulpgc.presence.infrastructure.http.RequestParameters.employeeIdOf;

class AttendanceRoutes implements RouteGroup {
    private final PresenceUseCases useCases;
    private final JsonCodec json;
    private final JsonReplier replier;

    AttendanceRoutes(PresenceUseCases useCases, JsonCodec json, JsonReplier replier) {
        this.useCases = useCases;
        this.json = json;
        this.replier = replier;
    }

    @Override
    public void registerIn(RoutesConfig routes) {
        routes.post("/api/employees/{employeeId}/clock-events", this::registerClockEvent);
        routes.get("/api/employees/{employeeId}/presence", this::currentPresence);
    }

    private void registerClockEvent(Context context) {
        ClockEventRequest request = json.fromJson(context.body(), ClockEventRequestJson.class).toRequestOf(employeeIdOf(context));
        replier.created(context, ClockEventJson.from(useCases.registerClockEvent().register(request)));
    }

    private void currentPresence(Context context) {
        replier.ok(context, CurrentPresenceJson.from(useCases.getCurrentPresence().currentPresenceOf(employeeIdOf(context))));
    }
}
