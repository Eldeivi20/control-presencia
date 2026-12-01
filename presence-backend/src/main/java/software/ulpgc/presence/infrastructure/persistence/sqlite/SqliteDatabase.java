package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Function;

public class SqliteDatabase {
    private static final int BUSY_TIMEOUT_MILLISECONDS = 5000;

    private final String url;
    private final Properties connectionProperties;

    public SqliteDatabase(Path file) {
        createParentDirectoryOf(file);
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
        this.connectionProperties = connectionProperties();
    }

    public static SqliteDatabase openWithSchema(Path file) {
        SqliteDatabase database = new SqliteDatabase(file);
        database.createSchemaIfMissing();
        return database;
    }

    public void createSchemaIfMissing() {
        write(session -> SqliteSchema.statements().forEach(session::execute));
    }

    public <T> T read(Function<SqliteSession, T> reading) {
        try (Connection connection = open()) {
            return reading.apply(new SqliteSession(connection));
        } catch (SQLException exception) {
            throw new PersistenceException("Could not read from " + url, exception);
        }
    }

    public void write(Consumer<SqliteSession> writing) {
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            runInTransaction(connection, writing);
        } catch (SQLException exception) {
            throw new PersistenceException("Could not write to " + url, exception);
        }
    }

    private static void runInTransaction(Connection connection, Consumer<SqliteSession> writing) throws SQLException {
        try {
            writing.accept(new SqliteSession(connection));
            connection.commit();
        } catch (RuntimeException exception) {
            connection.rollback();
            throw exception;
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(url, connectionProperties);
    }

    private static Properties connectionProperties() {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(BUSY_TIMEOUT_MILLISECONDS);
        return config.toProperties();
    }

    private static void createParentDirectoryOf(Path file) {
        Path directory = file.toAbsolutePath().getParent();
        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new PersistenceException("Could not create the database directory " + directory, exception);
        }
    }
}
