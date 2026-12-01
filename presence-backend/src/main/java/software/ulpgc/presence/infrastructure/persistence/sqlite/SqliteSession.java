package software.ulpgc.presence.infrastructure.persistence.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SqliteSession {
    private final Connection connection;

    SqliteSession(Connection connection) {
        this.connection = connection;
    }

    public void execute(String sql, Object... parameters) {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new PersistenceException("Could not execute: " + sql, exception);
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) {
        try (PreparedStatement statement = prepare(sql, parameters); ResultSet rows = statement.executeQuery()) {
            List<T> results = new ArrayList<>();
            while (rows.next()) results.add(mapper.map(rows));
            return results;
        } catch (SQLException exception) {
            throw new PersistenceException("Could not query: " + sql, exception);
        }
    }

    private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < parameters.length; index++) bind(statement, index + 1, parameters[index]);
        return statement;
    }

    private static void bind(PreparedStatement statement, int position, Object parameter) throws SQLException {
        if (parameter == null) statement.setNull(position, Types.NULL);
        else statement.setObject(position, parameter);
    }
}
