package kz.freelance.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/** Основная база: MySQL на FreeDB. */
public class MySqlDialect implements SqlDialect {
    private static final String TABLE_OPTIONS = " ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

    private final String url;
    private final String user;
    private final String password;

    public MySqlDialect(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public String getDisplayName() {
        return "FreeDB (MySQL)";
    }

    @Override
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public List<String> createTableStatements() {
        return List.of(
                "CREATE TABLE IF NOT EXISTS fl_users ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "full_name VARCHAR(120) NOT NULL, "
                        + "email VARCHAR(160) NOT NULL UNIQUE, "
                        + "password_hash CHAR(64) NOT NULL, "
                        + "role VARCHAR(20) NOT NULL, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)" + TABLE_OPTIONS,
                "CREATE TABLE IF NOT EXISTS fl_profiles ("
                        + "user_id INT PRIMARY KEY, "
                        + "skills VARCHAR(500) NOT NULL DEFAULT '', "
                        + "bio TEXT, "
                        + "hourly_rate DECIMAL(12,2) NOT NULL DEFAULT 0, "
                        + "FOREIGN KEY (user_id) REFERENCES fl_users(id) ON DELETE CASCADE)" + TABLE_OPTIONS,
                "CREATE TABLE IF NOT EXISTS fl_orders ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "client_id INT NOT NULL, "
                        + "title VARCHAR(180) NOT NULL, "
                        + "description TEXT NOT NULL, "
                        + "budget DECIMAL(12,2) NOT NULL, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'OPEN', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "FOREIGN KEY (client_id) REFERENCES fl_users(id) ON DELETE CASCADE)" + TABLE_OPTIONS,
                "CREATE TABLE IF NOT EXISTS fl_applications ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "order_id INT NOT NULL, "
                        + "freelancer_id INT NOT NULL, "
                        + "message TEXT NOT NULL, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'PENDING', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "UNIQUE (order_id, freelancer_id), "
                        + "FOREIGN KEY (order_id) REFERENCES fl_orders(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY (freelancer_id) REFERENCES fl_users(id) ON DELETE CASCADE)" + TABLE_OPTIONS);
    }
}
