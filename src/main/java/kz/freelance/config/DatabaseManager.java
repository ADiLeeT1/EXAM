package kz.freelance.config;

import kz.freelance.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Паттерн Singleton: одно общее подключение к базе на всё приложение.
 * Какая база (FreeDB или SQLite) — решает стратегия SqlDialect.
 */
public final class DatabaseManager {
    private static DatabaseManager instance;

    private SqlDialect dialect;
    private Connection connection;

    private DatabaseManager() {
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public synchronized void connect(SqlDialect newDialect) throws DataAccessException {
        try {
            Connection newConnection = newDialect.openConnection();
            new SchemaInitializer(newDialect).initialize(newConnection);
            closeQuietly();
            this.dialect = newDialect;
            this.connection = newConnection;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось подключиться к базе «" + newDialect.getDisplayName() + "»", e);
        }
    }

    public synchronized Connection getConnection() throws DataAccessException {
        if (dialect == null) {
            throw new IllegalStateException("База данных ещё не подключена");
        }
        try {
            if (connection == null || !connection.isValid(5)) {
                connection = dialect.openConnection();
            }
            return connection;
        } catch (SQLException e) {
            throw new DataAccessException("Связь с базой потеряна", e);
        }
    }

    public synchronized String getDatabaseName() {
        return dialect == null ? "не подключена" : dialect.getDisplayName();
    }

    private void closeQuietly() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // старое подключение больше не нужно
            }
        }
    }
}
