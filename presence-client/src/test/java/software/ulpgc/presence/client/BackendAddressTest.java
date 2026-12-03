package software.ulpgc.presence.client;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BackendAddressTest {
    @Test
    void defaultAddressIsTheLocalBackend() {
        assertEquals(URI.create("http://localhost:7070/api"), BackendAddress.from(Map.of(), new Properties()).baseUri());
    }

    @Test
    void environmentVariableChangesTheAddress() {
        BackendAddress address = BackendAddress.from(Map.of("PRESENCE_BACKEND_URL", "http://presence.test:8080/api"), new Properties());
        assertEquals(URI.create("http://presence.test:8080/api"), address.baseUri());
    }

    @Test
    void systemPropertyWinsOverTheEnvironmentVariable() {
        Properties systemProperties = new Properties();
        systemProperties.setProperty(BackendAddress.SETTING, "http://localhost:9090/api");
        BackendAddress address = BackendAddress.from(Map.of("PRESENCE_BACKEND_URL", "http://presence.test:8080/api"), systemProperties);
        assertEquals(URI.create("http://localhost:9090/api"), address.baseUri());
    }

    @Test
    void trailingSlashIsRemoved() {
        assertEquals(URI.create("http://localhost:7070/api"), BackendAddress.of("http://localhost:7070/api/").baseUri());
    }
}
