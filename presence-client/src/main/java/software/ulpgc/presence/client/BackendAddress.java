package software.ulpgc.presence.client;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

public record BackendAddress(URI baseUri) {
    public static final String SETTING = "presence.backend-url";
    public static final String ENVIRONMENT_VARIABLE = "PRESENCE_BACKEND_URL";
    public static final String DEFAULT_URL = "http://localhost:7070/api";

    public BackendAddress {
        baseUri = URI.create(withoutTrailingSlash(Objects.requireNonNull(baseUri, "backend url").toString()));
    }

    public static BackendAddress of(String url) {
        return new BackendAddress(URI.create(url));
    }

    public static BackendAddress fromEnvironment() {
        return from(System.getenv(), System.getProperties());
    }

    public static BackendAddress from(Map<String, String> environment, Properties systemProperties) {
        return of(Optional.ofNullable(systemProperties.getProperty(SETTING))
                .or(() -> Optional.ofNullable(environment.get(ENVIRONMENT_VARIABLE)))
                .orElse(DEFAULT_URL));
    }

    private static String withoutTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
