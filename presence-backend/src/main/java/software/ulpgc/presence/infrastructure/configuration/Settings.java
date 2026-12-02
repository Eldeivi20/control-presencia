package software.ulpgc.presence.infrastructure.configuration;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

record Settings(Properties defaults, Map<String, String> environment, Properties systemProperties) {
    <T> T parsed(String setting, Function<String, T> parser) {
        String value = valueOf(setting);
        try {
            return parser.apply(value);
        } catch (RuntimeException exception) {
            throw new InvalidConfigurationException(setting, value, exception);
        }
    }

    private String valueOf(String setting) {
        return Optional.ofNullable(systemProperties.getProperty(setting))
                .or(() -> Optional.ofNullable(environment.get(environmentVariableOf(setting))))
                .or(() -> Optional.ofNullable(defaults.getProperty(setting)))
                .orElseThrow(() -> new InvalidConfigurationException("Missing value for the setting " + setting));
    }

    static String environmentVariableOf(String setting) {
        return setting.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }
}
