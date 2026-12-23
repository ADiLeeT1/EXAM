package kz.freelance.config;

import kz.freelance.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Создаёт таблицы при первом запуске и заполняет пустую базу демо-данными. */
public class SchemaInitializer {
    private static final String DEMO_PASSWORD = "demo123";

    private final SqlDialect dialect;

    public SchemaInitializer(SqlDialect dialect) {
        this.dialect = dialect;
    }

    public void initialize(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : dialect.createTableStatements()) {
                statement.executeUpdate(sql);
            }
        }
        if (isEmpty(connection)) {
            insertDemoData(connection);
        }
    }

    private boolean isEmpty(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM fl_users")) {
            resultSet.next();
            return resultSet.getInt(1) == 0;
        }
    }

    private void insertDemoData(Connection connection) throws SQLException {
        int client = insertUser(connection, "Айжан Серикова", "client@demo.kz", "CLIENT");
        int java = insertUser(connection, "Данияр Ахметов", "freelancer@demo.kz", "FREELANCER");
        int designer = insertUser(connection, "Алина Ким", "designer@demo.kz", "FREELANCER");

        insertProfile(connection, java, "Java, SQL, Swing, Spring",
                "Java-разработчик, 3 года опыта, десктоп и бэкенд", 7000);
        insertProfile(connection, designer, "Figma, UI/UX, Photoshop",
                "Дизайнер интерфейсов и логотипов", 6000);

        int site = insertOrder(connection, client, "Сайт-визитка для кофейни",
                "Одностраничный сайт с меню и картой проезда", 150000);
        insertOrder(connection, client, "Логотип для бренда одежды",
                "Нужен логотип и фирменные цвета", 60000);
        insertOrder(connection, client, "Десктоп-приложение учёта склада",
                "Java Swing + MySQL, учёт товаров и остатков", 300000);

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO fl_applications (order_id, freelancer_id, message, status) VALUES (?, ?, ?, 'PENDING')")) {
            statement.setInt(1, site);
            statement.setInt(2, java);
            statement.setString(3, "Сделаю адаптивный сайт за 5 дней");
            statement.executeUpdate();
        }
    }

    private int insertUser(Connection connection, String name, String email, String role) throws SQLException {
        String sql = "INSERT INTO fl_users (full_name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, PasswordUtil.hash(DEMO_PASSWORD));
            statement.setString(4, role);
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private void insertProfile(Connection connection, int userId, String skills, String bio, double rate)
            throws SQLException {
        String sql = "INSERT INTO fl_profiles (user_id, skills, bio, hourly_rate) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, skills);
            statement.setString(3, bio);
            statement.setDouble(4, rate);
            statement.executeUpdate();
        }
    }

    private int insertOrder(Connection connection, int clientId, String title, String description, double budget)
            throws SQLException {
        String sql = "INSERT INTO fl_orders (client_id, title, description, budget, status) VALUES (?, ?, ?, ?, 'OPEN')";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, clientId);
            statement.setString(2, title);
            statement.setString(3, description);
            statement.setDouble(4, budget);
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    private int generatedId(Statement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            keys.next();
            return keys.getInt(1);
        }
    }
}
