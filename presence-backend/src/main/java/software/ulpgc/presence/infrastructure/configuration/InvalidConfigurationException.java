package software.ulpgc.presence.infrastructure.configuration;

public class InvalidConfigurationException extends RuntimeException {
    public InvalidConfigurationException(String setting, String value, Throwable cause) {
        super("Invalid value '" + value + "' for the setting " + setting, cause);
    }

    public InvalidConfigurationException(String message) {
        super(message);
    }
}
