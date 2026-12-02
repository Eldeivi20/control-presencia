package software.ulpgc.presence.infrastructure.http;

import io.javalin.Javalin;
import software.ulpgc.presence.infrastructure.http.json.JsonCodec;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import java.util.List;

public class PresenceHttpApi {
    private final Javalin server;

    public PresenceHttpApi(PresenceUseCases useCases) {
        JsonCodec json = new JsonCodec();
        JsonReplier replier = new JsonReplier(json);
        List<RouteGroup> routeGroups = List.of(
                new HealthRoutes(replier),
                new AdministrationRoutes(useCases, json, replier),
                new AttendanceRoutes(useCases, json, replier),
                new QueryRoutes(useCases, replier));
        this.server = Javalin.create(config -> {
            routeGroups.forEach(group -> group.registerIn(config.routes));
            new ErrorResponses(replier).registerIn(config.routes);
        });
    }

    public PresenceHttpApi start(int port) {
        server.start(port);
        return this;
    }

    public int port() {
        return server.port();
    }

    public void stop() {
        server.stop();
    }
}
