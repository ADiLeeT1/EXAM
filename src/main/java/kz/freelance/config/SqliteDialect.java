package kz.freelance.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Запасная база: локальный файл SQLite, работает без интернета. */
public class SqliteDialect implements SqlDialect {
    private final String file;

    public SqliteDialect(String file) {
        this.file = file;
    }

    @Override
    public String getDisplayName() {
        return "Локальная SQLite (" + file + ")";
    }

    @Override
    public Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    @Override
    public List<String> createTableStatements() {
        return List.of(
                "CREATE TABLE IF NOT EXISTS fl_users ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "full_name TEXT NOT NULL, "
                        + "email TEXT NOT NULL UNIQUE, "
                        + "password_hash TEXT NOT NULL, "
                        + "role TEXT NOT NULL, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                "CREATE TABLE IF NOT EXISTS fl_profiles ("
                        + "user_id INTEGER PRIMARY KEY, "
                        + "skills TEXT NOT NULL DEFAULT '', "
                        + "bio TEXT, "
                        + "hourly_rate REAL NOT NULL DEFAULT 0, "
                        + "FOREIGN KEY (user_id) REFERENCES fl_users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS fl_orders ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "client_id INTEGER NOT NULL, "
                        + "title TEXT NOT NULL, "
                        + "description TEXT NOT NULL, "
                        + "budget REAL NOT NULL, "
                        + "status TEXT NOT NULL DEFAULT 'OPEN', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "FOREIGN KEY (client_id) REFERENCES fl_users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS fl_applications ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "order_id INTEGER NOT NULL, "
                        + "freelancer_id INTEGER NOT NULL, "
                        + "message TEXT NOT NULL, "
                        + "status TEXT NOT NULL DEFAULT 'PENDING', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "UNIQUE (order_id, freelancer_id), "
                        + "FOREIGN KEY (order_id) REFERENCES fl_orders(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY (freelancer_id) REFERENCES fl_users(id) ON DELETE CASCADE)");
    }
}
