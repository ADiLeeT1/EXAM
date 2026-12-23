package kz.freelance.repository;

import kz.freelance.config.DatabaseManager;
import kz.freelance.exception.DataAccessException;
import kz.freelance.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcOrderRepository implements OrderRepository {
    private static final String SELECT_ORDERS = "SELECT " + RowMapper.ORDER_COLUMNS + " " + RowMapper.ORDER_JOIN;

    @Override
    public List<Order> findAll() throws DataAccessException {
        List<Order> orders = new ArrayList<>();
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ORDERS + " ORDER BY o.id DESC");
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(RowMapper.toOrder(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось загрузить заказы", e);
        }
        return orders;
    }

    @Override
    public Order findById(int id) throws DataAccessException {
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ORDERS + " WHERE o.id = ?")) {
                statement.setInt(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? RowMapper.toOrder(resultSet) : null;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось найти заказ", e);
        }
    }

    @Override
    public void save(Order order) throws DataAccessException {
        String sql = "INSERT INTO fl_orders (client_id, title, description, budget, status) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setInt(1, order.getClient().getId());
                statement.setString(2, order.getTitle());
                statement.setString(3, order.getDescription());
                statement.setDouble(4, order.getBudget());
                statement.setString(5, order.getStatus().name());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    order.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось создать заказ", e);
        }
    }

    @Override
    public void update(Order order) throws DataAccessException {
        String sql = "UPDATE fl_orders SET title = ?, description = ?, budget = ?, status = ? WHERE id = ?";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, order.getTitle());
                statement.setString(2, order.getDescription());
                statement.setDouble(3, order.getBudget());
                statement.setString(4, order.getStatus().name());
                statement.setInt(5, order.getId());
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить заказ", e);
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM fl_orders WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось удалить заказ", e);
        }
    }
}
