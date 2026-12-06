package software.ulpgc.presence.attendance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FrontendIndependenceTest {
    private static final Path APP_SOURCES = Path.of("src", "main", "java", "software", "ulpgc", "presence", "attendance");
    private static final String[] BACKEND_DATABASE_AND_TRANSPORT = {
            "software.ulpgc.presence.domain",
            "software.ulpgc.presence.application",
            "software.ulpgc.presence.infrastructure",
            "java.sql",
            "org.sqlite",
            "io.javalin",
            "java.net.http",
            "com.google.gson"};
    private static final String[] USER_INTERFACE_LIBRARIES = {"javax.swing", "java.awt"};

    @Test
    void appTalksToTheBackendOnlyThroughItsGateway() {
        assertEquals(List.of(), sourcesIn(APP_SOURCES).filter(importingAnyOf(BACKEND_DATABASE_AND_TRANSPORT)).toList());
    }

    @Test
    void commandsAndTextsDoNotDependOnTheUserInterfaceLibrary() {
        assertEquals(List.of(), Stream.concat(sourcesIn(APP_SOURCES.resolve("control")), sourcesIn(APP_SOURCES.resolve("view")))
                .filter(importingAnyOf(USER_INTERFACE_LIBRARIES))
                .toList());
    }

    private static Stream<Path> sourcesIn(Path folder) {
        try (Stream<Path> files = Files.walk(folder)) {
            List<Path> sources = files.filter(file -> file.toString().endsWith(".java")).toList();
            assertFalse(sources.isEmpty(), "No sources found in " + folder);
            return sources.stream();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Predicate<Path> importingAnyOf(String... forbiddenPackages) {
        return file -> {
            String source = contentOf(file);
            return Arrays.stream(forbiddenPackages)
                    .anyMatch(forbidden -> source.contains("import " + forbidden) || source.contains("import static " + forbidden));
        };
    }

    private static String contentOf(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
