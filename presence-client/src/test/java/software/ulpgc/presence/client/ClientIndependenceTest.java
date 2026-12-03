package software.ulpgc.presence.client;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ClientIndependenceTest {
    private static final Path CLIENT_SOURCES = Path.of("src", "main", "java", "software", "ulpgc", "presence", "client");
    private static final String[] BACKEND_DATABASE_AND_USER_INTERFACE = {
            "software.ulpgc.presence.domain",
            "software.ulpgc.presence.application",
            "software.ulpgc.presence.infrastructure",
            "java.sql",
            "org.sqlite",
            "io.javalin",
            "javax.swing",
            "java.awt"};

    @Test
    void clientOnlyKnowsTheHttpContractAndNeverTheBackendNorTheDatabase() {
        List<Path> sources = javaSourcesIn(CLIENT_SOURCES);
        assertFalse(sources.isEmpty());
        assertEquals(List.of(), sources.stream().filter(ClientIndependenceTest::importsForbiddenPackage).toList());
    }

    private static boolean importsForbiddenPackage(Path file) {
        String source = contentOf(file);
        return Arrays.stream(BACKEND_DATABASE_AND_USER_INTERFACE)
                .anyMatch(forbidden -> source.contains("import " + forbidden) || source.contains("import static " + forbidden));
    }

    private static List<Path> javaSourcesIn(Path folder) {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(file -> file.toString().endsWith(".java")).toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static String contentOf(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
