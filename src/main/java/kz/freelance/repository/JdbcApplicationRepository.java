package kz.freelance.repository;

import kz.freelance.config.DatabaseManager;
import kz.freelance.exception.DataAccessException;
import kz.freelance.model.Application;
import kz.freelance.model.ApplicationStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcApplicationRepository implements ApplicationRepository {
    private static final String SELECT_APPLICATIONS =
            "SELECT a.id AS application_id, a.message, a.status AS application_status, "
            + "f.id AS freelancer_id, f.full_name AS freelancer_name, f.email AS freelancer_email, "
            + RowMapper.ORDER_COLUMNS + " "
            + "FROM fl_applications a "
            + "JOIN fl_orders o ON o.id = a.order_id "
            + "JOIN fl_users c ON c.id = o.client_id "
            + "JOIN fl_users f ON f.id = a.freelancer_id ";

    @Override
    public List<Application> findByFreelancer(int freelancerId) throws DataAccessException {
        return query(SELECT_APPLICATIONS + "WHERE a.freelancer_id = ? ORDER BY a.id DESC", freelancerId);
    }

    @Override
    public List<Application> findByClient(int clientId) throws DataAccessException {
        return query(SELECT_APPLICATIONS + "WHERE o.client_id = ? ORDER BY a.id DESC", clientId);
    }

    @Override
    public List<Application> findByOrder(int orderId) throws DataAccessException {
        return query(SELECT_APPLICATIONS + "WHERE a.order_id = ? ORDER BY a.id", orderId);
    }

    @Override
    public Application findById(int id) throws DataAccessException {
        List<Application> found = query(SELECT_APPLICATIONS + "WHERE a.id = ?", id);
        return found.isEmpty() ? null : found.get(0);
    }

    @Override
    public boolean exists(int orderId, int freelancerId) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM fl_applications WHERE order_id = ? AND freelancer_id = ?";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, orderId);
                statement.setInt(2, freelancerId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось проверить отклик", e);
        }
    }

    @Override
    public void save(Application application) throws DataAccessException {
        String sql = "INSERT INTO fl_applications (order_id, freelancer_id, message, status) VALUES (?, ?, ?, ?)";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setInt(1, application.getOrder().getId());
                statement.setInt(2, application.getFreelancer().getId());
                statement.setString(3, application.getMessage());
                statement.setString(4, application.getStatus().name());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    application.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось отправить отклик", e);
        }
    }

    @Override
    public void updateStatus(int id, ApplicationStatus status) throws DataAccessException {
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE fl_applications SET status = ? WHERE id = ?")) {
                statement.setString(1, status.name());
                statement.setInt(2, id);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить статус отклика", e);
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM fl_applications WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось удалить отклик", e);
        }
    }

    private List<Application> query(String sql, int parameter) throws DataAccessException {
        List<Application> applications = new ArrayList<>();
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, parameter);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        applications.add(RowMapper.toApplication(resultSet));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось загрузить отклики", e);
        }
        return applications;
    }
}
