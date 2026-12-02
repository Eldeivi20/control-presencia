package software.ulpgc.presence.infrastructure.configuration;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;

import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackendConfigurationTest {
    private static Properties systemProperties(String setting, String value) {
        Properties properties = new Properties();
        properties.setProperty(setting, value);
        return properties;
    }

    @Test
    void defaultsComeFromThePropertiesFileWithARelativeDatabasePath() {
        BackendConfiguration configuration = BackendConfiguration.from(Map.of(), new Properties());
        assertEquals(7070, configuration.port());
        assertEquals(Path.of("data", "presence.db"), configuration.databaseFile());
        assertFalse(configuration.databaseFile().isAbsolute());
        assertEquals(ZoneId.of("Atlantic/Canary"), configuration.zone());
        assertEquals(PunctualityTolerance.ofMinutes(5), configuration.tolerance());
        assertTrue(configuration.loadsInitialData());
    }

    @Test
    void environmentVariablesOverrideTheDefaults() {
        BackendConfiguration configuration = BackendConfiguration.from(Map.of(
                "PRESENCE_PORT", "8080",
                "PRESENCE_DATABASE", "target/presence-test.db",
                "PRESENCE_TOLERANCE_MINUTES", "10",
                "PRESENCE_INITIAL_DATA", "false"), new Properties());
        assertEquals(8080, configuration.port());
        assertEquals(Path.of("target", "presence-test.db"), configuration.databaseFile());
        assertEquals(PunctualityTolerance.ofMinutes(10), configuration.tolerance());
        assertFalse(configuration.loadsInitialData());
    }

    @Test
    void systemPropertiesOverrideEnvironmentVariables() {
        BackendConfiguration configuration = BackendConfiguration.from(
                Map.of("PRESENCE_PORT", "8080"), systemProperties(BackendConfiguration.PORT, "9090"));
        assertEquals(9090, configuration.port());
    }

    @Test
    void invalidValueIsReportedWithItsSetting() {
        InvalidConfigurationException exception = assertThrows(InvalidConfigurationException.class,
                () -> BackendConfiguration.from(Map.of("PRESENCE_ZONE", "Nowhere/Island"), new Properties()));
        assertTrue(exception.getMessage().contains(BackendConfiguration.ZONE));
    }

    @Test
    void environmentVariableNameIsDerivedFromTheSetting() {
        assertEquals("PRESENCE_TOLERANCE_MINUTES", Settings.environmentVariableOf(BackendConfiguration.TOLERANCE_MINUTES));
    }
}
