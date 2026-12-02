package software.ulpgc.presence.infrastructure.configuration;

import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Map;
import java.util.Properties;

public record BackendConfiguration(int port, Path databaseFile, ZoneId zone, PunctualityTolerance tolerance, boolean loadsInitialData) {
    public static final String PORT = "presence.port";
    public static final String DATABASE = "presence.database";
    public static final String ZONE = "presence.zone";
    public static final String TOLERANCE_MINUTES = "presence.tolerance-minutes";
    public static final String INITIAL_DATA = "presence.initial-data";

    private static final String DEFAULTS_RESOURCE = "/presence-backend.properties";

    public static BackendConfiguration load() {
        return from(System.getenv(), System.getProperties());
    }

    public static BackendConfiguration from(Map<String, String> environment, Properties systemProperties) {
        Settings settings = new Settings(defaults(), environment, systemProperties);
        return new BackendConfiguration(
                settings.parsed(PORT, Integer::parseInt),
                settings.parsed(DATABASE, Path::of),
                settings.parsed(ZONE, ZoneId::of),
                settings.parsed(TOLERANCE_MINUTES, minutes -> PunctualityTolerance.ofMinutes(Long.parseLong(minutes))),
                settings.parsed(INITIAL_DATA, Boolean::parseBoolean));
    }

    private static Properties defaults() {
        try (InputStream resource = BackendConfiguration.class.getResourceAsStream(DEFAULTS_RESOURCE)) {
            if (resource == null) throw new InvalidConfigurationException("Missing default configuration " + DEFAULTS_RESOURCE);
            Properties defaults = new Properties();
            defaults.load(resource);
            return defaults;
        } catch (IOException exception) {
            throw new InvalidConfigurationException("Could not read the default configuration " + DEFAULTS_RESOURCE);
        }
    }
}
