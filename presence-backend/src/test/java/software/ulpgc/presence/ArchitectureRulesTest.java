package software.ulpgc.presence;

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

class ArchitectureRulesTest {
    private static final Path MAIN_SOURCES = Path.of("src", "main", "java", "software", "ulpgc", "presence");
    private static final String APPLICATION = "software.ulpgc.presence.application";
    private static final String INFRASTRUCTURE = "software.ulpgc.presence.infrastructure";
    private static final String[] FRAMEWORKS_AND_LIBRARIES = {"io.javalin", "com.google.gson", "java.sql", "org.sqlite", "javax.swing", "java.awt"};

    @Test
    void domainDependsOnNeitherTheApplicationNorTheInfrastructure() {
        assertEquals(List.of(), filesOf("domain").filter(importingAnyOf(APPLICATION, INFRASTRUCTURE)).toList());
    }

    @Test
    void applicationDoesNotDependOnTheInfrastructure() {
        assertEquals(List.of(), filesOf("application").filter(importingAnyOf(INFRASTRUCTURE)).toList());
    }

    @Test
    void domainAndApplicationUseNoFrameworkNorPersistenceLibrary() {
        assertEquals(List.of(), Stream.concat(filesOf("domain"), filesOf("application"))
                .filter(importingAnyOf(FRAMEWORKS_AND_LIBRARIES))
                .toList());
    }

    private static Stream<String> filesOf(String layer) {
        List<Path> sources = javaSourcesIn(MAIN_SOURCES.resolve(layer));
        assertFalse(sources.isEmpty(), "No sources found for layer " + layer);
        return sources.stream().map(Path::toString);
    }

    private static Predicate<String> importingAnyOf(String... forbiddenPackages) {
        return file -> {
            String source = contentOf(Path.of(file));
            return Arrays.stream(forbiddenPackages)
                    .anyMatch(forbidden -> source.contains("import " + forbidden) || source.contains("import static " + forbidden));
        };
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
