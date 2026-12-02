package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;
import software.ulpgc.presence.infrastructure.http.json.HealthJson;

class HealthRoutes implements RouteGroup {
    private final JsonReplier replier;

    HealthRoutes(JsonReplier replier) {
        this.replier = replier;
    }

    @Override
    public void registerIn(RoutesConfig routes) {
        routes.get("/api/health", context -> replier.ok(context, HealthJson.up()));
    }
}
