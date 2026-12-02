package software.ulpgc.presence.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presence.infrastructure.configuration.BackendConfiguration;
import software.ulpgc.presence.infrastructure.http.PresenceHttpApi;
import software.ulpgc.presence.infrastructure.time.SystemTimeProvider;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        BackendConfiguration configuration = BackendConfiguration.load();
        PresenceUseCases useCases = PresenceUseCases.wiredOverSqlite(
                configuration.databaseFile(),
                new SystemTimeProvider(configuration.zone()),
                configuration.tolerance());
        loadInitialDataIfRequested(configuration, useCases);
        new PresenceHttpApi(useCases).start(configuration.port());
        LOGGER.info("Presence backend listening on http://localhost:{}/api with the database {}",
                configuration.port(), configuration.databaseFile().toAbsolutePath());
    }

    private static void loadInitialDataIfRequested(BackendConfiguration configuration, PresenceUseCases useCases) {
        if (configuration.loadsInitialData() && useCases.initialDataLoader().loadIfEmpty())
            LOGGER.info("Initial test data loaded relative to today");
    }
}
