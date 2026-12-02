package software.ulpgc.presence.infrastructure.http;

import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import java.nio.file.Path;
import java.time.LocalDateTime;

final class RunningBackend implements AutoCloseable {
    static final LocalDateTime WEDNESDAY_AT_10 = LocalDateTime.of(2026, 11, 25, 10, 0);
    private static final int ANY_FREE_PORT = 0;

    private final PresenceHttpApi api;
    private final ApiClient client;

    private RunningBackend(PresenceHttpApi api) {
        this.api = api;
        this.client = new ApiClient(api.port());
    }

    static RunningBackend withInitialDataIn(Path folder) {
        PresenceUseCases useCases = PresenceUseCases.wiredOverSqlite(
                folder.resolve("presence.db"), () -> WEDNESDAY_AT_10, PunctualityTolerance.ofMinutes(5));
        useCases.initialDataLoader().loadIfEmpty();
        return new RunningBackend(new PresenceHttpApi(useCases).start(ANY_FREE_PORT));
    }

    ApiClient client() {
        return client;
    }

    @Override
    public void close() {
        api.stop();
    }
}
