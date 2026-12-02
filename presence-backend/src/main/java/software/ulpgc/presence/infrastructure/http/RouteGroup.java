package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;

interface RouteGroup {
    void registerIn(RoutesConfig routes);
}
